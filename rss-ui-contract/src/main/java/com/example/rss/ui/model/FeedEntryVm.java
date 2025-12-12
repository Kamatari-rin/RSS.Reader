package com.example.rss.ui.model;

import java.time.Instant;

public record FeedEntryVm(
        String id,
        String title,
        Instant publishedAt,
        String link,
        String contentHtml,
        boolean read
) {
    @Override
    public String toString() {
        return title;
    }
}
