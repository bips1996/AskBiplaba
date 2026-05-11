package com.askbiplaba.integration.openai;

import com.askbiplaba.application.port.ChatPort;
import com.askbiplaba.config.OpenAiAvailability;
import com.askbiplaba.config.OpenAiProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import static com.askbiplaba.config.OpenAiClientConfig.OPENAI_WEB_CLIENT;

@Service
public class OpenAIChatClient implements ChatPort {

    private static final Logger log = LoggerFactory.getLogger(OpenAIChatClient.class);

    private final WebClient openAiWebClient;
    private final OpenAiProperties props;
    private final ObjectMapper objectMapper;

    public OpenAIChatClient(@Qualifier(OPENAI_WEB_CLIENT) WebClient openAiWebClient,
                            OpenAiProperties props,
                            ObjectMapper objectMapper) {
        this.openAiWebClient = openAiWebClient;
        this.props = props;
        this.objectMapper = objectMapper;
    }

    @Override
    public String chat(String systemPrompt, String userMessage) {
        OpenAiAvailability.requireApiKey(props);
        ObjectNode body = objectMapper.createObjectNode();
        body.put("model", props.getChatModel());
        ArrayNode messages = body.putArray("messages");
        ObjectNode sys = messages.addObject();
        sys.put("role", "system");
        sys.put("content", systemPrompt);
        ObjectNode user = messages.addObject();
        user.put("role", "user");
        user.put("content", userMessage);

        try {
            String raw = openAiWebClient.post()
                    .uri("/chat/completions")
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            return parseAssistantContent(raw);
        } catch (WebClientResponseException e) {
            log.error("OpenAI chat failed: {} {}", e.getStatusCode(), e.getResponseBodyAsString());
            if (e.getStatusCode().value() == 401) {
                throw new IllegalStateException(
                        "OpenAI returned 401 UNAUTHORIZED: check OPENAI_API_KEY and restart.",
                        e);
            }
            if (e.getStatusCode().value() == 429 && OpenAiErrorCodes.isInsufficientQuota(e, objectMapper)) {
                throw new IllegalStateException(
                        "OpenAI account has no usable quota (insufficient_quota). Fix billing at "
                                + "https://platform.openai.com/account/billing — same as embeddings; chat will fail too until quota is available.",
                        e);
            }
            throw new IllegalStateException("Chat request failed: " + e.getStatusCode(), e);
        }
    }

    private String parseAssistantContent(String raw) {
        try {
            JsonNode root = objectMapper.readTree(raw);
            JsonNode choice0 = root.path("choices").path(0);
            String content = choice0.path("message").path("content").asText("");
            if (content.isEmpty()) {
                throw new IllegalStateException("Empty assistant content");
            }
            return content;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse chat completion JSON", e);
        }
    }
}
