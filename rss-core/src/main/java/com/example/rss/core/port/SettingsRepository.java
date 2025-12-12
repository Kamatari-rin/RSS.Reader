package com.example.rss.core.port;

import java.time.Instant;
import java.util.Optional;

public interface SettingsRepository {

    Optional<Instant> getLastRun();

    void setLastRun(Instant instant);
}
