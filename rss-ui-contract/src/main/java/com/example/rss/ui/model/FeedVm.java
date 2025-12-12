package com.example.rss.ui.model;

import java.util.List;

public record FeedVm(
        String id,
        String name,
        String categoryId,
        List<FeedEntryVm> entries
) {
    @Override
    public String toString() {
        return name;
    }
}
