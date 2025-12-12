package com.example.feedreader.rss.ui;

import com.example.rss.core.application.ai.AskAiUseCase;
import com.example.rss.core.application.category.*;
import com.example.rss.core.application.feed.*;
import com.example.rss.core.domain.FeedSource;
import com.example.rss.core.domain.FeedUrl;
import com.example.rss.core.event.EventBus;
import com.example.rss.core.port.*;
import com.example.rss.infra.ai.OllamaAiClient;
import com.example.rss.infra.event.SimpleEventBus;
import com.example.rss.infra.fetcher.RomeRssFetcher;
import com.example.rss.infra.repository.JsonCategoryRepository;
import com.example.rss.infra.repository.JsonFeedRepository;
import com.example.rss.infra.settings.FileSettingsRepository;
import com.example.rss.ui.contract.FeedView;
import com.example.rss.ui.presenter.FeedPresenter;
import com.example.rss.ui.presenter.FeedTreeBuilder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;

public final class AppConfigNetBeans {

    public record Paths(Path configDir, Path settingsFile, Path feedsFile, Path categoriesFile) {
        static Paths defaultPaths() throws IOException {
            Path dir = Path.of(System.getProperty("user.home"), ".rss-reader");
            Files.createDirectories(dir);
            return new Paths(
                    dir,
                    dir.resolve("settings.json"),
                    dir.resolve("feeds.json"),
                    dir.resolve("categories.json")
            );
        }
    }

    private final EventBus eventBus;
    private final RefreshFeedsUseCase refreshFeedsUseCase;
    private final AskAiUseCase askAiUseCase; // nullable
    private final CategoryManagement categoryManagement;
    private final FeedManagement feedManagement;

    public AppConfigNetBeans() {
        this(true, true); // useAi=true, seedDemoData=true
    }

    public AppConfigNetBeans(boolean useAi) {
        this(useAi, true);
    }

    public AppConfigNetBeans(boolean useAi, boolean seedDemoData) {
        try {
            Paths paths = Paths.defaultPaths();

            SettingsRepository settingsRepository = new FileSettingsRepository(paths.settingsFile());
            FeedRepository feedRepository = new JsonFeedRepository(paths.feedsFile());
            CategoryRepository categoryRepository = new JsonCategoryRepository(paths.categoriesFile());

            if (seedDemoData) {
                ensureDemoData(feedRepository);
            }

            this.eventBus = new SimpleEventBus();

            RssFetcher rssFetcher = new RomeRssFetcher();
            Clock clock = Clock.systemUTC();

            AiClient aiClient = useAi
                    ? new OllamaAiClient(java.net.URI.create("http://localhost:11434/api/generate"), "llama3")
                    : null;

            this.refreshFeedsUseCase = new RefreshFeedsUseCase(
                    feedRepository,
                    settingsRepository,
                    rssFetcher,
                    eventBus,
                    clock
            );

            this.askAiUseCase = (aiClient != null) ? new AskAiUseCase(aiClient) : null;

            // Categories
            var addCategory = new AddCategoryUseCase(categoryRepository);
            var renameCategory = new RenameCategoryUseCase(categoryRepository);
            var removeCategory = new RemoveCategoryAndUnassignFeedsUseCase(categoryRepository, feedRepository);
            var getAllCategories = new GetAllCategoriesUseCase(categoryRepository);
            var getById = new GetCategoryByIdUseCase(categoryRepository);

            this.categoryManagement = new DefaultCategoryManagement(
                    getById,
                    addCategory,
                    renameCategory,
                    removeCategory,
                    getAllCategories
            );

            // Feeds
            var addFeed = new AddFeedUseCase(feedRepository);
            var removeFeed = new RemoveFeedUseCase(feedRepository);
            var moveFeed = new MoveFeedToCategoryUseCase(feedRepository);
            var getAllFeedSources = new GetAllFeedSourcesUseCase(feedRepository);

            this.feedManagement = new DefaultFeedManagement(
                    addFeed,
                    removeFeed,
                    moveFeed,
                    getAllFeedSources
            );

        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize NetBeans configuration", e);
        }
    }

    private static void ensureDemoData(FeedRepository feedRepository) {
        if (feedRepository.findAllSources().isEmpty()) {
            feedRepository.saveSource(new FeedSource(
                    new FeedUrl("https://news.ycombinator.com/rss"),
                    "Hacker News",
                    null,
                    true
            ));
        }
    }

    public EventBus eventBus() {
        return eventBus;
    }
    
    public AskAiUseCase getAskAiUseCase() {
        return askAiUseCase;
    }

    public FeedPresenter createPresenter(FeedView view) {
        return new FeedPresenter(
                view,
                refreshFeedsUseCase,
                askAiUseCase,
                categoryManagement,
                feedManagement,
                new FeedTreeBuilder()
        );
    }
}
