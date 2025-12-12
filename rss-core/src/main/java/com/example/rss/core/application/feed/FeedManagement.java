package com.example.rss.core.application.feed;

import com.example.rss.core.domain.FeedSource;

import java.util.List;

public interface FeedManagement {

    void add(String url, String name, String categoryId);

    void remove(String feedId);

    void moveToCategory(String feedId, String categoryId);

    List<FeedSource> getAllSources();
}
