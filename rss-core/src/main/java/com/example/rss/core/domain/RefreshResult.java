package com.example.rss.core.domain;

import java.time.Instant;
import java.util.List;

public record RefreshResult(
        Instant lastRun,
        List<FeedEntry> newEntries,
        List<FeedEntry> allEntries,
        boolean firstRun
) {

    public static RefreshResult firstRun(List<FeedEntry> fetched) {
        return new RefreshResult(Instant.EPOCH, fetched, fetched, true);
    }

    public static RefreshResult normal(Instant lastRun, List<FeedEntry> newEntries, List<FeedEntry> allEntries) {
        return new RefreshResult(lastRun, newEntries, allEntries, false);
    }
}
