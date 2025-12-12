package com.example.rss.swing.config;

import com.example.rss.core.application.ai.AskAiUseCase;
import com.example.rss.core.application.category.*;
import com.example.rss.core.application.feed.*;
import com.example.rss.core.event.EventBus;
import com.example.rss.core.port.*;

import java.time.Clock;

public final class UseCaseFactory {

    private UseCaseFactory() {}

    public record Built(
            RefreshFeedsUseCase refreshFeedsUseCase,
            AskAiUseCase askAiUseCase,
            CategoryManagement categoryManagement,
            FeedManagement feedManagement
    ) {}

    public static Built build(EventBus eventBus,
                              FeedRepository feedRepository,
                              CategoryRepository categoryRepository,
                              SettingsRepository settingsRepository,
                              RssFetcher rssFetcher,
                              AiClient aiClient,
                              Clock clock) {

        RefreshFeedsUseCase refresh = new RefreshFeedsUseCase(
                feedRepository,
                settingsRepository,
                rssFetcher,
                eventBus,
                clock
        );

        AskAiUseCase askAi = (aiClient != null) ? new AskAiUseCase(aiClient) : null;

        // Categories UC
        AddCategoryUseCase addCategory = new AddCategoryUseCase(categoryRepository);
        RenameCategoryUseCase renameCategory = new RenameCategoryUseCase(categoryRepository);
        RemoveCategoryAndUnassignFeedsUseCase removeCategory =
                new RemoveCategoryAndUnassignFeedsUseCase(categoryRepository, feedRepository);
        GetAllCategoriesUseCase getAllCategories = new GetAllCategoriesUseCase(categoryRepository);
        GetCategoryByIdUseCase getById = new GetCategoryByIdUseCase(categoryRepository);

        CategoryManagement categories = new DefaultCategoryManagement(
                getById,
                addCategory,
                renameCategory,
                removeCategory,
                getAllCategories
        );

        // Feeds UC
        AddFeedUseCase addFeed = new AddFeedUseCase(feedRepository);
        RemoveFeedUseCase removeFeed = new RemoveFeedUseCase(feedRepository);
        MoveFeedToCategoryUseCase moveFeed = new MoveFeedToCategoryUseCase(feedRepository);
        GetAllFeedSourcesUseCase getAllSources = new GetAllFeedSourcesUseCase(feedRepository);

        FeedManagement feeds = new DefaultFeedManagement(
                addFeed,
                removeFeed,
                moveFeed,
                getAllSources
        );

        return new Built(refresh, askAi, categories, feeds);
    }
}
