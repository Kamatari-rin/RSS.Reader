package com.example.rss.core.port;

import com.example.rss.core.domain.FeedEntry;
import com.example.rss.core.domain.FeedSource;

import java.util.List;

public interface RssFetcher {

    List<FeedEntry> fetchEntries(List<FeedSource> sources);
}
