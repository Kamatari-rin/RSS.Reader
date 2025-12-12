package com.example.rss.core.application.feed;

import com.example.rss.core.domain.FeedSource;
import com.example.rss.core.port.FeedRepository;

import java.util.List;
import java.util.Objects;

public class GetAllFeedSourcesUseCase {

    private final FeedRepository feedRepository;

    public GetAllFeedSourcesUseCase(FeedRepository feedRepository) {
        this.feedRepository = Objects.requireNonNull(feedRepository, "feedRepository must not be null");
    }

    public List<FeedSource> getAll() {
        return feedRepository.findAllSources();
    }
}
