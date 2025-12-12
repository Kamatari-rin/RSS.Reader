package com.example.rss.ui.presenter;

import com.example.rss.core.domain.Category;
import com.example.rss.core.domain.FeedEntry;
import com.example.rss.core.domain.FeedSource;
import com.example.rss.ui.model.CategoryVm;
import com.example.rss.ui.model.FeedEntryVm;
import com.example.rss.ui.model.FeedTreeVm;
import com.example.rss.ui.model.FeedVm;

import java.util.*;
import java.util.stream.Collectors;

public class FeedTreeBuilder {

    private static final String UNCATEGORIZED_ID = null;
    private static final String UNCATEGORIZED_NAME = "Uncategorized";

    public List<FeedEntry> filterEntries(List<FeedEntry> base, String keyword) {
        if (keyword == null || keyword.isBlank()) return base;
        String lower = keyword.toLowerCase();
        return base.stream()
                .filter(entry ->
                        (entry.title() != null && entry.title().toLowerCase().contains(lower)) ||
                                (entry.content() != null && entry.content().toLowerCase().contains(lower))
                )
                .toList();
    }

    /**
     * Строит дерево VM: категории -> фиды -> записи.
     */
    public FeedTreeVm buildTreeVm(List<Category> categories,
                                  List<FeedSource> sources,
                                  List<FeedEntry> entries) {

        Map<String, List<FeedEntry>> entriesBySourceUrl = entries.stream()
                .collect(Collectors.groupingBy(e -> e.sourceUrl().value()));

        Map<String, List<FeedSource>> sourcesByCategory = sources.stream()
                .collect(Collectors.groupingBy(s -> s.categoryId() == null ? "" : s.categoryId()));

        List<CategoryVm> categoryVms = new ArrayList<>();

        for (Category c : categories) {
            String catId = c.id();
            List<FeedSource> inCat = sourcesByCategory.getOrDefault(catId, List.of());

            List<FeedVm> feedVms = inCat.stream()
                    .map(fs -> toFeedVm(fs, entriesBySourceUrl.getOrDefault(fs.url().value(), List.of())))
                    .toList();

            categoryVms.add(new CategoryVm(catId, c.name(), feedVms));
        }

        List<FeedSource> uncategorized = sourcesByCategory.getOrDefault("", List.of());
        if (!uncategorized.isEmpty()) {
            List<FeedVm> feedVms = uncategorized.stream()
                    .map(fs -> toFeedVm(fs, entriesBySourceUrl.getOrDefault(fs.url().value(), List.of())))
                    .toList();

            categoryVms.add(new CategoryVm(
                    UNCATEGORIZED_ID,
                    UNCATEGORIZED_NAME,
                    feedVms
            ));
        }

        return new FeedTreeVm(categoryVms);
    }

    private FeedVm toFeedVm(FeedSource source, List<FeedEntry> entries) {
        List<FeedEntryVm> entryVms = entries.stream()
                .map(this::toEntryVm)
                .toList();

        return new FeedVm(
                source.url().value(),
                source.name(),
                source.categoryId(),
                entryVms
        );
    }

    private FeedEntryVm toEntryVm(FeedEntry e) {
        return new FeedEntryVm(
                e.id(),
                e.title(),
                e.publishedAt(),
                e.link(),
                e.content(),
                e.read()
        );
    }
}
