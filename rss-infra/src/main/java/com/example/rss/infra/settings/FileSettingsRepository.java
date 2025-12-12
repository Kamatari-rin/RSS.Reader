package com.example.rss.infra.settings;

import com.example.rss.core.port.SettingsRepository;
import com.example.rss.infra.json.ObjectMapperFactory;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Optional;

public class FileSettingsRepository implements SettingsRepository {

    private final Path file;
    private final ObjectMapper mapper;

    public FileSettingsRepository(Path file) {
        this.file = file;
        this.mapper = ObjectMapperFactory.get();
    }

    private record StoredSettings(String lastRun) {}

    @Override
    public Optional<Instant> getLastRun() {
        if (!Files.exists(file)) return Optional.empty();
        try {
            StoredSettings s = mapper.readValue(file.toFile(), StoredSettings.class);
            if (s.lastRun() == null || s.lastRun().isBlank()) return Optional.empty();
            return Optional.of(Instant.parse(s.lastRun()));
        } catch (IOException e) {
            throw new RuntimeException("Failed to read settings file: " + file, e);
        }
    }

    @Override
    public void setLastRun(Instant instant) {
        try {
            Files.createDirectories(file.getParent());
            mapper.writerWithDefaultPrettyPrinter()
                    .writeValue(file.toFile(), new StoredSettings(instant.toString()));
        } catch (IOException e) {
            throw new RuntimeException("Failed to write settings file: " + file, e);
        }
    }
}
