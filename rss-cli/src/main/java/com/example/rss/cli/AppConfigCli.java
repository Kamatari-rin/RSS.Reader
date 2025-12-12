package com.example.rss.cli;

import com.example.rss.core.application.ai.AskAiUseCase;
import com.example.rss.core.application.feed.AddFeedUseCase;
import com.example.rss.core.application.feed.RefreshFeedsUseCase;
import com.example.rss.core.application.feed.RemoveFeedUseCase;
import com.example.rss.core.domain.FeedSource;
import com.example.rss.core.domain.FeedUrl;
import com.example.rss.core.event.EventBus;
import com.example.rss.core.port.AiClient;
import com.example.rss.core.port.FeedRepository;
import com.example.rss.core.port.RssFetcher;
import com.example.rss.core.port.SettingsRepository;
import com.example.rss.infra.ai.OllamaAiClient;
import com.example.rss.infra.event.SimpleEventBus;
import com.example.rss.infra.fetcher.RomeRssFetcher;
import com.example.rss.infra.repository.JsonFeedRepository;
import com.example.rss.infra.settings.FileSettingsRepository;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;

public final class AppConfigCli {

    private final RefreshFeedsUseCase refreshFeedsUseCase;
    private final AddFeedUseCase addFeedUseCase;
    private final RemoveFeedUseCase removeFeedUseCase;
    private final AskAiUseCase askAiUseCase; // nullable

    public AppConfigCli() {
        this(true);
    }

    public AppConfigCli(boolean useAi) {
        try {
            Path configDir = Path.of(System.getProperty("user.home"), ".rss-reader");
            Files.createDirectories(configDir);

            Path settingsFile = configDir.resolve("settings.json");
            Path feedsFile = configDir.resolve("feeds.json");

            SettingsRepository settingsRepository = new FileSettingsRepository(settingsFile);
            FeedRepository feedRepository = new JsonFeedRepository(feedsFile);

            seedDemoFeedIfEmpty(feedRepository);

            RssFetcher rssFetcher = new RomeRssFetcher();
            EventBus eventBus = new SimpleEventBus();
            Clock clock = Clock.systemUTC();

            this.refreshFeedsUseCase = new RefreshFeedsUseCase(
                    feedRepository,
                    settingsRepository,
                    rssFetcher,
                    eventBus,
                    clock
            );

            this.addFeedUseCase = new AddFeedUseCase(feedRepository);
            this.removeFeedUseCase = new RemoveFeedUseCase(feedRepository);

            AiClient aiClient = useAi
                    ? new OllamaAiClient(URI.create("http://localhost:11434/api/generate"), "llama3")
                    : null;
            this.askAiUseCase = (aiClient != null) ? new AskAiUseCase(aiClient) : null;

        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize CLI configuration", e);
        }
    }

    private static void seedDemoFeedIfEmpty(FeedRepository feedRepository) {
        List<FeedSource> existing = feedRepository.findAllSources();
        if (!existing.isEmpty()) return;

        feedRepository.saveSource(new FeedSource(
                new FeedUrl("https://news.ycombinator.com/rss"),
                "Hacker News",
                null,
                true
        ));
    }

    public AskAiUseCase askAiUseCase() {
        return askAiUseCase;
    }

    public RefreshFeedsUseCase refreshFeedsUseCase() {
        return refreshFeedsUseCase;
    }

    public AddFeedUseCase addFeedUseCase() {
        return addFeedUseCase;
    }

    public RemoveFeedUseCase removeFeedUseCase() {
        return removeFeedUseCase;
    }
}
