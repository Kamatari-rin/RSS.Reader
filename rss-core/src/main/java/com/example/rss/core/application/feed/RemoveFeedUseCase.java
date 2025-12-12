package com.example.rss.core.application.feed;

import com.example.rss.core.domain.FeedUrl;
import com.example.rss.core.port.FeedRepository;

import java.util.Objects;

public class RemoveFeedUseCase {

    private final FeedRepository feedRepository;

    public RemoveFeedUseCase(FeedRepository feedRepository) {
        this.feedRepository = Objects.requireNonNull(feedRepository, "feedRepository must not be null");
    }

    public void remove(String url) {
        Objects.requireNonNull(url, "url must not be null");
        FeedUrl feedUrl = new FeedUrl(url);
        feedRepository.removeSource(feedUrl);
    }
}
