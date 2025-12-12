package com.example.rss.core.application.feed;

import com.example.rss.core.domain.FeedSource;
import com.example.rss.core.domain.FeedUrl;
import com.example.rss.core.port.FeedRepository;

import java.util.Objects;

public class MoveFeedToCategoryUseCase {

    private final FeedRepository feedRepository;

    public MoveFeedToCategoryUseCase(FeedRepository feedRepository) {
        this.feedRepository = Objects.requireNonNull(feedRepository, "feedRepository must not be null");
    }

    public void move(String feedId, String targetCategoryId) {
        Objects.requireNonNull(feedId, "feedId must not be null");

        FeedUrl url = new FeedUrl(feedId);
        FeedSource source = feedRepository.findSourceByUrl(url)
                .orElseThrow(() -> new IllegalArgumentException("Feed not found: " + feedId));

        feedRepository.saveSource(source.withCategoryId(targetCategoryId));
    }
}
