package com.example.rss.ui.model;

import java.util.List;

public record CategoryVm(
        String id,
        String name,
        List<FeedVm> feeds
) {
    @Override
    public String toString() {
        return name;
    }
}
