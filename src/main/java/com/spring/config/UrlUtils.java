package com.spring.config;

public final class UrlUtils {

    private UrlUtils() {
    }

    public static String normalizeUrl(String rawUrl) {
        if (rawUrl == null) {
            return null;
        }
        String trimmed = rawUrl.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        if (!trimmed.startsWith("/") && !trimmed.matches("(?i)^https?://.*")) {
            return "https://" + trimmed;
        }
        return trimmed;
    }
}
