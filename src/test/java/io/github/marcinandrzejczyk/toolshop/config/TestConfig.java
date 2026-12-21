package io.github.marcinandrzejczyk.toolshop.config;

import java.time.Duration;

public final class TestConfig {

    private TestConfig() {
    }

    public static String baseUrl() {
        return get("baseUrl", "BASE_URL", "https://practicesoftwaretesting.com");
    }

    public static String apiUrl() {
        return get("apiUrl", "API_URL", "https://api.practicesoftwaretesting.com");
    }

    public static String browser() {
        return get("browser", "BROWSER", "chrome");
    }

    public static boolean headless() {
        return Boolean.parseBoolean(get("headless", "HEADLESS", "false"));
    }

    public static Duration timeout() {
        return Duration.ofSeconds(Long.parseLong(get("timeoutSeconds", "TIMEOUT_SECONDS", "10")));
    }

    private static String get(String property, String envVariable, String defaultValue) {
        String value = System.getProperty(property);
        if (value == null || value.isBlank()) {
            value = System.getenv(envVariable);
        }
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
