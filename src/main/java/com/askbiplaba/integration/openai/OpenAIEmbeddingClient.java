package com.askbiplaba.integration.openai;

import com.askbiplaba.application.port.EmbeddingPort;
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

import java.util.ArrayList;
import java.util.List;

import static com.askbiplaba.config.OpenAiClientConfig.OPENAI_WEB_CLIENT;

@Service
public class OpenAIEmbeddingClient implements EmbeddingPort {

    private static final Logger log = LoggerFactory.getLogger(OpenAIEmbeddingClient.class);

    private final WebClient openAiWebClient;
    private final OpenAiProperties props;
    private final ObjectMapper objectMapper;

    public OpenAIEmbeddingClient(@Qualifier(OPENAI_WEB_CLIENT) WebClient openAiWebClient,
                                 OpenAiProperties props,
                                 ObjectMapper objectMapper) {
        this.openAiWebClient = openAiWebClient;
        this.props = props;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<float[]> embedTexts(List<String> texts) {
        if (texts == null || texts.isEmpty()) {
            return List.of();
        }
        OpenAiAvailability.requireApiKey(props);
        int batchSize = Math.max(1, props.getEmbeddingBatchSize());
        List<float[]> all = new ArrayList<>(texts.size());
        for (int from = 0; from < texts.size(); from += batchSize) {
            int to = Math.min(from + batchSize, texts.size());
            List<String> batch = texts.subList(from, to);
            all.addAll(embedBatchWithRetries(batch));
            if (to < texts.size()) {
                sleep(props.getEmbeddingMinDelayBetweenBatchesMs());
            }
        }
        return all;
    }

    private List<float[]> embedBatchWithRetries(List<String> batch) {
        int maxRetries = Math.max(0, props.getEmbeddingMaxRetries());
        long baseMs = Math.max(100L, props.getEmbeddingRetryBaseDelayMs());

        for (int attempt = 0; ; attempt++) {
            try {
                return postEmbeddingsAndParse(batch);
            } catch (IllegalStateException e) {
                throw e;
            } catch (WebClientResponseException e) {
                int code = e.getStatusCode().value();
                log.error("OpenAI embeddings failed: {} {}", e.getStatusCode(), e.getResponseBodyAsString());

                if (code < 400) {
                    throw new IllegalStateException(
                            "Unexpected WebClient error with HTTP " + e.getStatusCode()
                                    + ". Body snippet: " + abbreviate(e.getResponseBodyAsString()), e);
                }

                if (code == 401) {
                    throw new IllegalStateException(
                            "OpenAI returned 401 UNAUTHORIZED: the API key is missing, wrong, or revoked. "
                                    + "Fix OPENAI_API_KEY (no extra spaces/quotes), create a new key at "
                                    + "https://platform.openai.com/api-keys if needed, then restart.",
                            e);
                }

                if (code == 429 && OpenAiErrorCodes.isInsufficientQuota(e, objectMapper)) {
                    throw new IllegalStateException(
                            "OpenAI account has no usable quota (insufficient_quota). This is a billing issue, not a "
                                    + "bug in the app: add a payment method or credits at "
                                    + "https://platform.openai.com/account/billing , check usage limits, and ensure "
                                    + "your organization/key has access to the models you configured. "
                                    + "Docs: https://platform.openai.com/docs/guides/error-codes/api-errors",
                            e);
                }

                boolean retryable = (code == 429 || code == 503) && attempt < maxRetries;
                if (retryable) {
                    long waitMs = backoffWaitMs(e, attempt, baseMs);
                    log.warn("OpenAI embeddings {} — retry {}/{} after {} ms", code, attempt + 1, maxRetries, waitMs);
                    sleep(waitMs);
                    continue;
                }

                if (code == 429) {
                    throw new IllegalStateException(
                            "OpenAI rate limit (429) without insufficient_quota: wait and retry, or lower "
                                    + "openai.embedding-batch-size / raise openai.embedding-min-delay-between-batches-ms. "
                                    + "See https://platform.openai.com/docs/guides/rate-limits",
                            e);
                }
                if (code == 400) {
                    throw new IllegalStateException(
                            "OpenAI embeddings rejected the request (400). Often one input is too long or the batch is "
                                    + "too large — lower `openai.embedding-max-chars-per-input`, shrink synced GitHub/portfolio "
                                    + "data (`datasync.*`), or reduce `openai.embedding-batch-size`. API body: "
                                    + abbreviate(e.getResponseBodyAsString()),
                            e);
                }
                throw new IllegalStateException(
                        "Embedding request failed: " + e.getStatusCode() + " — " + abbreviate(e.getResponseBodyAsString()),
                        e);
            }
        }
    }

    private List<float[]> postEmbeddingsAndParse(List<String> batch) {
        int cap = Math.max(2000, props.getEmbeddingMaxCharsPerInput());
        ObjectNode body = objectMapper.createObjectNode();
        body.put("model", props.getEmbeddingModel());
        ArrayNode inputs = body.putArray("input");
        for (String t : batch) {
            inputs.add(truncateForEmbedding(t, cap));
        }

        String raw = openAiWebClient.post()
                .uri("/embeddings")
                .bodyValue(body)
                .retrieve()
                .bodyToMono(String.class)
                .block();
        if (raw == null || raw.isBlank()) {
            throw new IllegalStateException("OpenAI embeddings returned an empty response body");
        }
        try {
            return parseEmbeddings(raw, batch.size());
        } catch (IllegalStateException e) {
            throw new IllegalStateException(
                    "Could not parse embeddings JSON (wrong response shape — often oversized batch or proxy HTML). "
                            + "Try smaller `openai.embedding-batch-size` / `openai.embedding-max-chars-per-input` and "
                            + "less `datasync` content. Snippet: " + abbreviate(raw),
                    e);
        }
    }

    private static String truncateForEmbedding(String text, int maxChars) {
        if (text == null) {
            return "";
        }
        if (text.length() <= maxChars) {
            return text;
        }
        return text.substring(0, maxChars) + "\n…(truncated for embedding)";
    }

    private static String abbreviate(String s) {
        if (s == null) {
            return "";
        }
        String t = s.strip();
        return t.length() > 600 ? t.substring(0, 600) + "…" : t;
    }

    private static long backoffWaitMs(WebClientResponseException e, int attemptZeroBased, long baseMs) {
        String ra = e.getHeaders().getFirst("Retry-After");
        if (ra != null && !ra.isBlank()) {
            try {
                double seconds = Double.parseDouble(ra.trim());
                long fromHeader = (long) (seconds * 1000);
                if (fromHeader > 0) {
                    return Math.min(fromHeader, 120_000L);
                }
            } catch (NumberFormatException ignored) {
            }
        }
        long exp = baseMs * (1L << Math.min(attemptZeroBased, 6));
        return Math.min(exp, 60_000L);
    }

    private static void sleep(long ms) {
        if (ms <= 0) {
            return;
        }
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted during embedding backoff", ie);
        }
    }

    private List<float[]> parseEmbeddings(String raw, int expectedCount) {
        try {
            JsonNode root = objectMapper.readTree(raw);
            JsonNode data = root.path("data");
            if (!data.isArray() || data.size() != expectedCount) {
                throw new IllegalStateException("Unexpected embeddings response shape");
            }
            List<JsonNode> items = new ArrayList<>();
            data.forEach(items::add);
            items.sort((a, b) -> Integer.compare(a.path("index").asInt(0), b.path("index").asInt(0)));

            List<float[]> out = new ArrayList<>(expectedCount);
            for (JsonNode item : items) {
                JsonNode emb = item.path("embedding");
                if (!emb.isArray()) {
                    throw new IllegalStateException("Missing embedding array in item");
                }
                float[] vec = new float[emb.size()];
                for (int j = 0; j < emb.size(); j++) {
                    vec[j] = (float) emb.get(j).asDouble();
                }
                out.add(vec);
            }
            return out;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse embeddings JSON", e);
        }
    }
}
