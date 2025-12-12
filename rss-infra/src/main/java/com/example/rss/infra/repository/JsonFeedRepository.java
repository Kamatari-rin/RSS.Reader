package com.example.rss.infra.repository;

import com.example.rss.core.domain.FeedEntry;
import com.example.rss.core.domain.FeedSource;
import com.example.rss.core.domain.FeedUrl;
import com.example.rss.core.port.FeedRepository;
import com.example.rss.infra.json.ObjectMapperFactory;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JsonFeedRepository implements FeedRepository {

    private final Path file;
    private final ObjectMapper mapper;

    private record StoredFeedSource(String url, String name, String categoryId, boolean enabled) {}

    public JsonFeedRepository(Path file) {
        this.file = file;
        this.mapper = ObjectMapperFactory.get();
    }

    @Override
    public List<FeedSource> findAllSources() {
        if (!Files.exists(file)) {
            return List.of();
        }
        try {
            List<StoredFeedSource> stored = mapper.readValue(
                    file.toFile(),
                    new TypeReference<List<StoredFeedSource>>() {}
            );
            List<FeedSource> result = new ArrayList<>();
            for (StoredFeedSource s : stored) {
                result.add(new FeedSource(
                        new FeedUrl(s.url()),
                        s.name(),
                        s.categoryId(),
                        s.enabled()
                ));
            }
            return result;
        } catch (IOException e) {
            throw new RuntimeException("Failed to read feeds file: " + file, e);
        }
    }

    @Override
    public void saveSource(FeedSource source) {
        List<FeedSource> all = new ArrayList<>(findAllSources());
        // удалим существующий с тем же URL
        all.removeIf(s -> s.url().equals(source.url()));
        all.add(source);
        writeAll(all);
    }

    @Override
    public void removeSource(FeedUrl url) {
        List<FeedSource> all = new ArrayList<>(findAllSources());
        all.removeIf(s -> s.url().equals(url));
        writeAll(all);
    }

    @Override
    public Optional<FeedSource> findSourceByUrl(FeedUrl url) {
        return findAllSources().stream()
                .filter(s -> s.url().equals(url))
                .findFirst();
    }

    @Override
    public List<FeedEntry> findEntriesSince(Instant since) {
        return List.of();
    }

    @Override
    public void saveEntries(List<FeedEntry> entries) {

    }

    private void writeAll(List<FeedSource> sources) {
        try {
            List<StoredFeedSource> stored = new ArrayList<>();
            for (FeedSource s : sources) {
                stored.add(new StoredFeedSource(
                        s.url().value(),
                        s.name(),
                        s.categoryId(),
                        s.enabled()
                ));
            }
            Files.createDirectories(file.getParent());
            mapper.writerWithDefaultPrettyPrinter().writeValue(file.toFile(), stored);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write feeds file: " + file, e);
        }
    }
}
