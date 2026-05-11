package com.askbiplaba.config;

public final class OpenAiAvailability {

    private OpenAiAvailability() {
    }

    public static void requireApiKey(OpenAiProperties props) {
        String key = props.getApiKey();
        if (key == null || key.isBlank()) {
            throw new IllegalStateException(
                    "OpenAI API key is missing. Set OPENAI_API_KEY (or openai.api-key) and restart, "
                            + "or export it in the same shell before mvn spring-boot:run. "
                            + "See https://platform.openai.com/api-keys");
        }
    }
}
