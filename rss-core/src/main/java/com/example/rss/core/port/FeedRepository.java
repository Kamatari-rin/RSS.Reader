package com.example.rss.core.port;

import com.example.rss.core.domain.FeedEntry;
import com.example.rss.core.domain.FeedSource;
import com.example.rss.core.domain.FeedUrl;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface FeedRepository {

    List<FeedSource> findAllSources();

    void saveSource(FeedSource source);

    void removeSource(FeedUrl url);

    Optional<FeedSource> findSourceByUrl(FeedUrl url);

    List<FeedEntry> findEntriesSince(Instant since);

    void saveEntries(List<FeedEntry> entries);
}
