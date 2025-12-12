package com.example.rss.infra.repository;

import com.example.rss.core.domain.FeedEntry;
import com.example.rss.core.domain.FeedSource;
import com.example.rss.core.domain.FeedUrl;
import com.example.rss.core.port.FeedRepository;

import java.time.Instant;
import java.util.*;

public class StubFeedRepository implements FeedRepository {

    private final List<FeedSource> sources = new ArrayList<>();
    private final List<FeedEntry> entries = new ArrayList<>();

    @Override
    public List<FeedSource> findAllSources() {
        return List.copyOf(sources);
    }

    @Override
    public void saveSource(FeedSource source) {
        removeSource(source.url());
        sources.add(source);
    }

    @Override
    public void removeSource(FeedUrl url) {
        sources.removeIf(s -> s.url().equals(url));
    }

    @Override
    public Optional<FeedSource> findSourceByUrl(FeedUrl url) {
        return sources.stream().filter(s -> s.url().equals(url)).findFirst();
    }

    @Override
    public List<FeedEntry> findEntriesSince(Instant since) {
        return entries.stream()
                .filter(e -> e.publishedAt().isAfter(since))
                .toList();
    }

    @Override
    public void saveEntries(List<FeedEntry> entries) {
        this.entries.addAll(entries);
    }
}
