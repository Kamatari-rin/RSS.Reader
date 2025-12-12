package com.example.rss.core.application.feed;

import com.example.rss.core.domain.FeedSource;

import java.util.List;
import java.util.Objects;

public class DefaultFeedManagement implements FeedManagement {

    private final AddFeedUseCase addFeedUseCase;
    private final RemoveFeedUseCase removeFeedUseCase;
    private final MoveFeedToCategoryUseCase moveFeedToCategoryUseCase;
    private final GetAllFeedSourcesUseCase getAllFeedSourcesUseCase;

    public DefaultFeedManagement(AddFeedUseCase addFeedUseCase,
                                 RemoveFeedUseCase removeFeedUseCase,
                                 MoveFeedToCategoryUseCase moveFeedToCategoryUseCase,
                                 GetAllFeedSourcesUseCase getAllFeedSourcesUseCase) {
        this.addFeedUseCase = Objects.requireNonNull(addFeedUseCase, "addFeedUseCase must not be null");
        this.removeFeedUseCase = Objects.requireNonNull(removeFeedUseCase, "removeFeedUseCase must not be null");
        this.moveFeedToCategoryUseCase = Objects.requireNonNull(moveFeedToCategoryUseCase, "moveFeedToCategoryUseCase must not be null");
        this.getAllFeedSourcesUseCase = Objects.requireNonNull(getAllFeedSourcesUseCase, "getAllFeedSourcesUseCase must not be null");
    }

    @Override
    public void add(String url, String name, String categoryId) {
        addFeedUseCase.add(url, name, categoryId);
    }

    @Override
    public void remove(String feedId) {
        removeFeedUseCase.remove(feedId);
    }

    @Override
    public void moveToCategory(String feedId, String categoryId) {
        moveFeedToCategoryUseCase.move(feedId, categoryId);
    }

    @Override
    public List<FeedSource> getAllSources() {
        return getAllFeedSourcesUseCase.getAll();
    }
}
