package com.askbiplaba.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
@EnableConfigurationProperties(OpenAiProperties.class)
public class OpenAiClientConfig {

    public static final String OPENAI_WEB_CLIENT = "openAiWebClient";

    @Bean
    @Qualifier(OPENAI_WEB_CLIENT)
    public WebClient openAiWebClient(OpenAiProperties props) {
        String key = normalizeApiKey(props.getApiKey());
        props.setApiKey(key);

        WebClient.Builder builder = WebClient.builder()
                .baseUrl(props.getBaseUrl().replaceAll("/$", ""))
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
        if (!key.isEmpty()) {
            builder.defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + key);
        }
        return builder.build();
    }

    static String normalizeApiKey(String raw) {
        if (raw == null) {
            return "";
        }
        String key = raw.strip();
        if ((key.startsWith("\"") && key.endsWith("\"")) || (key.startsWith("'") && key.endsWith("'"))) {
            key = key.substring(1, key.length() - 1).strip();
        }
        return key;
    }
}
