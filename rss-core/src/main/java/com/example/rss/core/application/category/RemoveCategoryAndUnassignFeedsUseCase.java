package com.example.rss.core.application.category;

import com.example.rss.core.domain.FeedSource;
import com.example.rss.core.port.CategoryRepository;
import com.example.rss.core.port.FeedRepository;

import java.util.List;
import java.util.Objects;

public class RemoveCategoryAndUnassignFeedsUseCase {

    private final CategoryRepository categoryRepository;
    private final FeedRepository feedRepository;

    public RemoveCategoryAndUnassignFeedsUseCase(CategoryRepository categoryRepository,
                                                 FeedRepository feedRepository) {
        this.categoryRepository = Objects.requireNonNull(categoryRepository, "categoryRepository must not be null");
        this.feedRepository = Objects.requireNonNull(feedRepository, "feedRepository must not be null");
    }

    public void remove(String categoryId) {
        Objects.requireNonNull(categoryId, "categoryId must not be null");

        List<FeedSource> allSources = feedRepository.findAllSources();
        for (FeedSource s : allSources) {
            if (categoryId.equals(s.categoryId())) {
                feedRepository.saveSource(s.withCategoryId(null));
            }
        }

        categoryRepository.remove(categoryId);
    }
}
