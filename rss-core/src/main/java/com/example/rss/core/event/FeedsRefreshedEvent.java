package com.example.rss.core.event;

import com.example.rss.core.domain.RefreshResult;

public record FeedsRefreshedEvent(RefreshResult result) implements Event {
}
