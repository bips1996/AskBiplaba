package com.askbiplaba.integration.openai;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.nio.charset.StandardCharsets;

public final class OpenAiErrorCodes {

    private OpenAiErrorCodes() {
    }

    public static final String INSUFFICIENT_QUOTA = "insufficient_quota";

    public static String parseErrorCode(WebClientResponseException e, ObjectMapper objectMapper) {
        try {
            String raw = e.getResponseBodyAsString(StandardCharsets.UTF_8);
            if (raw == null || raw.isBlank()) {
                return null;
            }
            String code = objectMapper.readTree(raw).path("error").path("code").asText("");
            return code.isEmpty() ? null : code;
        } catch (Exception ignored) {
            return null;
        }
    }

    public static boolean isInsufficientQuota(WebClientResponseException e, ObjectMapper objectMapper) {
        return INSUFFICIENT_QUOTA.equals(parseErrorCode(e, objectMapper));
    }
}
