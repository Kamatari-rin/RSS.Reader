package com.example.rss.infra.mapper;

import com.example.rss.core.domain.FeedEntry;
import com.example.rss.core.domain.FeedSource;
import com.example.rss.core.domain.FeedUrl;
import com.rometools.rome.feed.synd.SyndContent;
import com.rometools.rome.feed.synd.SyndEntry;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.Objects;
import java.util.Optional;

public class RomeFeedMapper {

    private static final ZoneId UTC = ZoneId.of("UTC");

    public FeedEntry toDomain(SyndEntry entry, FeedSource source) {
        String id = computeId(entry, source.url());
        String title = Optional.ofNullable(entry.getTitle()).orElse("(no title)");
        String content = extractContent(entry);
        Instant publishedAt = extractPublishedAt(entry);
        String link = Optional.ofNullable(entry.getLink()).orElse("");

        return new FeedEntry(
                id,
                title,
                content,
                publishedAt,
                source.url(),
                link,
                false
        );
    }

    private String computeId(SyndEntry entry, FeedUrl url) {
        if (entry.getUri() != null && !entry.getUri().isBlank()) {
            return entry.getUri();
        }
        if (entry.getLink() != null && !entry.getLink().isBlank()) {
            return entry.getLink();
        }
        String base = (entry.getTitle() != null ? entry.getTitle() : "") +
                (entry.getPublishedDate() != null ? entry.getPublishedDate().getTime() : "");
        return url.value() + "#" + Integer.toHexString(Objects.hash(base));
    }

    private String extractContent(SyndEntry entry) {
        if (entry.getContents() != null && !entry.getContents().isEmpty()) {
            SyndContent c = entry.getContents().get(0);
            if (c.getValue() != null && !c.getValue().isBlank()) {
                return c.getValue();
            }
        }
        if (entry.getDescription() != null && entry.getDescription().getValue() != null) {
            return entry.getDescription().getValue();
        }
        return "";
    }

    private Instant extractPublishedAt(SyndEntry entry) {
        Date date = entry.getPublishedDate();
        if (date != null) return date.toInstant();

        Date updated = entry.getUpdatedDate();
        if (updated != null) return updated.toInstant();

        return ZonedDateTime.now(UTC).toInstant();
    }
}
