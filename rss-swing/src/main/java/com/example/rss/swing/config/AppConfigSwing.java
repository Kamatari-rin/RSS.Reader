package com.example.rss.swing.config;

import com.example.rss.core.event.EventBus;
import com.example.rss.core.port.*;
import com.example.rss.infra.event.SimpleEventBus;
import com.example.rss.infra.fetcher.RomeRssFetcher;
import com.example.rss.ui.contract.FeedView;
import com.example.rss.ui.presenter.FeedPresenter;
import com.example.rss.ui.presenter.FeedTreeBuilder;

import java.time.Clock;
import java.util.Objects;

public final class AppConfigSwing {

    private final EventBus eventBus;
    private final UseCaseFactory.Built built;

    private AppConfigSwing(EventBus eventBus, UseCaseFactory.Built built) {
        this.eventBus = Objects.requireNonNull(eventBus);
        this.built = Objects.requireNonNull(built);
    }

    public static AppConfigSwing create(AppPaths paths, AiConfig aiConfig) {
        EventBus eventBus = new SimpleEventBus();

        FeedRepository feedRepository = RepositoriesFactory.feedRepository(paths);
        CategoryRepository categoryRepository = RepositoriesFactory.categoryRepository(paths);
        SettingsRepository settingsRepository = RepositoriesFactory.settingsRepository(paths);

        RssFetcher rssFetcher = new RomeRssFetcher();
        AiClient aiClient = AiClientFactory.create(aiConfig);

        var built = UseCaseFactory.build(
                eventBus,
                feedRepository,
                categoryRepository,
                settingsRepository,
                rssFetcher,
                aiClient,
                Clock.systemUTC()
        );

        return new AppConfigSwing(eventBus, built);
    }

    public static AppConfigSwing defaultConfig(boolean useAi) {
        AppPaths paths = AppPaths.defaultPaths();
        AiConfig aiConfig = useAi ? AiConfig.ollamaDefault() : AiConfig.disabled();
        return create(paths, aiConfig);
    }

    public EventBus eventBus() {
        return eventBus;
    }

    public FeedPresenter createPresenter(FeedView view) {
        return new FeedPresenter(
                view,
                built.refreshFeedsUseCase(),
                built.askAiUseCase(),
                built.categoryManagement(),
                built.feedManagement(),
                new FeedTreeBuilder()
        );
    }
}
