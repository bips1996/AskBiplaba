package com.askbiplaba;

import io.github.cdimascio.dotenv.Dotenv;

public final class DotEnvBootstrap {

    private DotEnvBootstrap() {
    }

    public static void load() {
        String dir = System.getProperty("user.dir", ".");
        try {
            Dotenv dotenv = Dotenv.configure()
                    .directory(dir)
                    .filename(".env")
                    .ignoreIfMissing()
                    .load();
            dotenv.entries().forEach(e -> {
                String key = e.getKey();
                if (key == null || key.isBlank()) {
                    return;
                }
                String envVal = System.getenv(key);
                if (envVal != null && !envVal.isBlank()) {
                    return;
                }
                String val = e.getValue();
                if (val == null) {
                    return;
                }
                String trimmed = val.strip();
                if ((trimmed.startsWith("\"") && trimmed.endsWith("\""))
                        || (trimmed.startsWith("'") && trimmed.endsWith("'"))) {
                    trimmed = trimmed.substring(1, trimmed.length() - 1).strip();
                }
                if (!trimmed.isEmpty() && System.getProperty(key) == null) {
                    System.setProperty(key, trimmed);
                }
            });
        } catch (Exception ignored) {
            // .env is optional; invalid files must not block startup
        }
    }
}
