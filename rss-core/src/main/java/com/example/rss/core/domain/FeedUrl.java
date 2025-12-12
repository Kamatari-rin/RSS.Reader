package com.example.rss.core.domain;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Objects;

public record FeedUrl(String value) {

    public FeedUrl(String value) {
        Objects.requireNonNull(value, "URL must not be null");
        String trimmed = value.trim();
        try {
            URI uri = new URI(trimmed);
            if (!uri.isAbsolute()) {
                throw new IllegalArgumentException("URL must be absolute: " + trimmed);
            }
            this.value = uri.normalize().toString();
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Invalid feed URL: " + trimmed, e);
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
