package com.example.rss.core.domain;

import java.time.Instant;
import java.util.Objects;

public record FeedEntry(
        String id,
        String title,
        String content,
        Instant publishedAt,
        FeedUrl sourceUrl,
        String link,
        boolean read
) {
    public FeedEntry {
        id = Objects.requireNonNull(id, "id must not be null").trim();
        title = Objects.requireNonNull(title, "title must not be null").trim();
        if (title.isEmpty()) {
            throw new IllegalArgumentException("title must not be blank");
        }
        publishedAt = Objects.requireNonNull(publishedAt, "publishedAt must not be null");
        sourceUrl = Objects.requireNonNull(sourceUrl, "sourceUrl must not be null");
        content = content == null ? "" : content;
        link = link == null ? "" : link;
    }

    public boolean hasLink() {
        return !link.isEmpty();
    }

    public FeedEntry markRead() {
        return read ? this : new FeedEntry(id, title, content, publishedAt, sourceUrl, link, true);
    }

    public FeedEntry markUnread() {
        return read ? new FeedEntry(id, title, content, publishedAt, sourceUrl, link, false) : this;
    }
}
