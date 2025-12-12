package com.example.rss.swing.config;

import com.example.rss.core.port.CategoryRepository;
import com.example.rss.core.port.FeedRepository;
import com.example.rss.core.port.SettingsRepository;
import com.example.rss.infra.repository.JsonCategoryRepository;
import com.example.rss.infra.repository.JsonFeedRepository;
import com.example.rss.infra.settings.FileSettingsRepository;

public final class RepositoriesFactory {

    private RepositoriesFactory() {}

    public static FeedRepository feedRepository(AppPaths paths) {
        return new JsonFeedRepository(paths.feedsFile());
    }

    public static CategoryRepository categoryRepository(AppPaths paths) {
        return new JsonCategoryRepository(paths.categoriesFile());
    }

    public static SettingsRepository settingsRepository(AppPaths paths) {
        return new FileSettingsRepository(paths.settingsFile());
    }
}
