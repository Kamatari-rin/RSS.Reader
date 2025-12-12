package com.example.rss.core.application.feed;

import com.example.rss.core.domain.FeedEntry;
import com.example.rss.core.domain.FeedSource;
import com.example.rss.core.domain.RefreshResult;
import com.example.rss.core.event.EventBus;
import com.example.rss.core.event.FeedsRefreshedEvent;
import com.example.rss.core.port.FeedRepository;
import com.example.rss.core.port.RssFetcher;
import com.example.rss.core.port.SettingsRepository;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

public class RefreshFeedsUseCase {

    private final FeedRepository feedRepository;
    private final SettingsRepository settingsRepository;
    private final RssFetcher rssFetcher;
    private final EventBus eventBus;
    private final Clock clock;

    public RefreshFeedsUseCase(FeedRepository feedRepository,
                               SettingsRepository settingsRepository,
                               RssFetcher rssFetcher,
                               EventBus eventBus,
                               Clock clock) {
        this.feedRepository = Objects.requireNonNull(feedRepository, "feedRepository must not be null");
        this.settingsRepository = Objects.requireNonNull(settingsRepository, "settingsRepository must not be null");
        this.rssFetcher = Objects.requireNonNull(rssFetcher, "rssFetcher must not be null");
        this.eventBus = Objects.requireNonNull(eventBus, "eventBus must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public RefreshResult refresh() {
        Instant now = Instant.now(clock);
        var lastRunOpt = settingsRepository.getLastRun();
        boolean firstRun = lastRunOpt.isEmpty();
        Instant lastRun = lastRunOpt.orElse(Instant.EPOCH);

        List<FeedSource> sources = feedRepository.findAllSources();
        List<FeedEntry> fetched = rssFetcher.fetchEntries(sources);

        List<FeedEntry> newEntries = fetched.stream()
                .filter(e -> e.publishedAt().isAfter(lastRun))
                .toList();

        if (!newEntries.isEmpty()) {
            feedRepository.saveEntries(newEntries);
        }
        settingsRepository.setLastRun(now);

        RefreshResult result = firstRun
                ? RefreshResult.firstRun(fetched)
                : RefreshResult.normal(lastRun, newEntries, fetched);

        eventBus.publish(new FeedsRefreshedEvent(result));
        return result;
    }

}
