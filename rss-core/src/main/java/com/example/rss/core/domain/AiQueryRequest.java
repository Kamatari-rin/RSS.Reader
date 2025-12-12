package com.example.rss.core.domain;

import java.util.List;
import java.util.Objects;

public record AiQueryRequest(
        String question,
        List<FeedEntry> entries,
        int maxTokens,
        double temperature
) {
    public AiQueryRequest {
        Objects.requireNonNull(question, "question must not be null");
        Objects.requireNonNull(entries, "entries must not be null");
        if (maxTokens <= 0) {
            throw new IllegalArgumentException("maxTokens must be > 0");
        }
        if (temperature < 0.0 || temperature > 1.0) {
            throw new IllegalArgumentException("temperature must be in [0.0, 1.0]");
        }
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String question;
        private List<FeedEntry> entries = List.of();
        private int maxTokens = 512;
        private double temperature = 0.3;

        public Builder question(String question) {
            this.question = question;
            return this;
        }

        public Builder entries(List<FeedEntry> entries) {
            this.entries = entries;
            return this;
        }

        public Builder maxTokens(int maxTokens) {
            this.maxTokens = maxTokens;
            return this;
        }

        public Builder temperature(double temperature) {
            this.temperature = temperature;
            return this;
        }

        public AiQueryRequest build() {
            return new AiQueryRequest(question, entries, maxTokens, temperature);
        }
    }
}
