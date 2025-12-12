package com.example.rss.swing.config;

import java.nio.file.Path;
import java.nio.file.Paths;

public record AppPaths(Path appDir, Path feedsFile, Path categoriesFile, Path settingsFile) {

    public static AppPaths defaultPaths() {
        Path dir = Paths.get(System.getProperty("user.home"), ".rss-reader");
        return new AppPaths(
                dir,
                dir.resolve("feeds.json"),
                dir.resolve("categories.json"),
                dir.resolve("settings.json")
        );
    }
}
