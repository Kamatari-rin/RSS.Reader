package com.example.rss.core.domain;

import java.util.Objects;

public record FeedSource(
        FeedUrl url,
        String name,
        String categoryId,
        boolean enabled
) {

    public FeedSource {
        url = Objects.requireNonNull(url, "url must not be null");
        name = Objects.requireNonNull(name, "name must not be null").trim();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Feed name must not be blank");
        }
    }

    public FeedSource enable() {
        return new FeedSource(url, name, categoryId, true);
    }

    public FeedSource disable() {
        return new FeedSource(url, name, categoryId, false);
    }

    public FeedSource withCategoryId(String newCategoryId) {
        return new FeedSource(url, name, newCategoryId, enabled);
    }

    public FeedSource withName(String newName) {
        return new FeedSource(url, newName, categoryId, enabled);
    }
}
