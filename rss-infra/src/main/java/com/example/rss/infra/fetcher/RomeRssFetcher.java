package com.example.rss.infra.fetcher;

import com.example.rss.core.domain.FeedEntry;
import com.example.rss.core.domain.FeedSource;
import com.example.rss.core.port.RssFetcher;
import com.example.rss.infra.mapper.RomeFeedMapper;
import com.rometools.rome.feed.synd.SyndEntry;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.FeedException;
import com.rometools.rome.io.SyndFeedInput;
import com.rometools.rome.io.XmlReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class RomeRssFetcher implements RssFetcher {

    private static final Logger log = LoggerFactory.getLogger(RomeRssFetcher.class);

    private final RomeFeedMapper mapper = new RomeFeedMapper();

    @Override
    public List<FeedEntry> fetchEntries(List<FeedSource> sources) {
        if (sources.isEmpty()) {
            return List.of();
        }

        List<FeedEntry> result = new ArrayList<>();

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Callable<List<FeedEntry>>> tasks = sources.stream()
                    .filter(FeedSource::enabled)
                    .map(source -> (Callable<List<FeedEntry>>) () -> fetchSingleSource(source))
                    .toList();

            List<Future<List<FeedEntry>>> futures = executor.invokeAll(tasks);

            for (Future<List<FeedEntry>> f : futures) {
                try {
                    result.addAll(f.get());
                } catch (ExecutionException e) {
                    log.warn("Error while fetching one of the feeds", e.getCause());
                }
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("RSS fetching interrupted", e);
        }

        log.info("Fetched {} entries from {} sources", result.size(), sources.size());
        return result;
    }

    private List<FeedEntry> fetchSingleSource(FeedSource source) {
        List<FeedEntry> entries = new ArrayList<>();
        try {
            log.info("Fetching feed from {}", source.url().value());
            URL url = new URL(source.url().value());

            SyndFeedInput input = new SyndFeedInput();
            try (XmlReader reader = new XmlReader(url)) {
                SyndFeed feed = input.build(reader);
                for (Object o : feed.getEntries()) {
                    SyndEntry syndEntry = (SyndEntry) o;
                    entries.add(mapper.toDomain(syndEntry, source));
                }
            }
        } catch (FeedException fe) {
            log.warn("Failed to parse feed {}: {}", source.url().value(), fe.getMessage());
        } catch (Exception e) {
            log.warn("Failed to fetch feed {}: {}", source.url().value(), e.toString());
        }
        return entries;
    }
}
