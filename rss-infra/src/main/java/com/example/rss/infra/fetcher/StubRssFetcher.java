package com.example.rss.infra.fetcher;

import com.example.rss.core.domain.FeedEntry;
import com.example.rss.core.domain.FeedSource;
import com.example.rss.core.domain.FeedUrl;
import com.example.rss.core.port.RssFetcher;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class StubRssFetcher implements RssFetcher {

    @Override
    public List<FeedEntry> fetchEntries(List<FeedSource> sources) {
        List<FeedEntry> list = new ArrayList<>();

        for (FeedSource s : sources) {
            list.add(new FeedEntry(
                    "id-" + s.url().value() + "-" + Instant.now(),
                    "Test news from " + s.name(),
                    "This is fake content",
                    Instant.now(),
                    s.url(),
                    "http://example.com",
                    false
            ));
        }

        return list;
    }
}
