package com.example.rss.core.application.feed;

import com.example.rss.core.domain.FeedSource;
import com.example.rss.core.domain.FeedUrl;
import com.example.rss.core.port.FeedRepository;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Objects;

public class AddFeedUseCase {

    private final FeedRepository feedRepository;

    public AddFeedUseCase(FeedRepository feedRepository) {
        this.feedRepository = Objects.requireNonNull(feedRepository, "feedRepository must not be null");
    }

    public void add(String url, String displayName, String categoryId) {
        Objects.requireNonNull(url, "url must not be null");
        FeedUrl feedUrl = new FeedUrl(url);

        feedRepository.findSourceByUrl(feedUrl).ifPresent(existing -> {
            throw new IllegalStateException("Feed already exists: " + url);
        });

        String name = (displayName != null && !displayName.isBlank())
                ? displayName.trim()
                : deriveNameFromUrl(feedUrl.value());

        FeedSource source = new FeedSource(
                feedUrl,
                name,
                categoryId,
                true
        );

        feedRepository.saveSource(source);
    }

    private String deriveNameFromUrl(String value) {
        try {
            URI uri = new URI(value);
            String host = uri.getHost();
            String path = uri.getPath();

            if (host == null) {
                return value;
            }

            host = host.toLowerCase();
            if (host.startsWith("www.")) {
                host = host.substring(4);
            }

            String slug = null;
            if (path != null && !path.isBlank()) {
                String[] parts = path.split("/");
                for (int i = parts.length - 1; i >= 0; i--) {
                    if (!parts[i].isBlank()) {
                        slug = parts[i];
                        break;
                    }
                }
            }

            if (slug == null) {
                return capitalize(firstLabel(host));
            }

            String label = slug.replace('-', ' ').replace('_', ' ');
            return capitalize(label);

        } catch (URISyntaxException e) {
            return value;
        }
    }

    private String firstLabel(String host) {
        int dot = host.indexOf('.');
        return (dot > 0) ? host.substring(0, dot) : host;
    }

    private String capitalize(String s) {
        if (s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
