package com.example.rss.ui.presenter;

import com.example.rss.core.application.ai.AskAiUseCase;
import com.example.rss.core.application.category.CategoryManagement;
import com.example.rss.core.application.feed.FeedManagement;
import com.example.rss.core.application.feed.RefreshFeedsUseCase;
import com.example.rss.core.domain.AiQueryRequest;
import com.example.rss.core.domain.Category;
import com.example.rss.core.domain.FeedEntry;
import com.example.rss.core.domain.FeedSource;
import com.example.rss.core.domain.RefreshResult;
import com.example.rss.ui.contract.FeedView;
import com.example.rss.ui.model.CategoryVm;
import com.example.rss.ui.model.FeedEntryVm;
import com.example.rss.ui.model.FeedTreeVm;
import com.example.rss.ui.rendering.FeedHtmlRenderer;

import java.util.List;
import java.util.Objects;

public class FeedPresenter {

    private final FeedView view;

    private final RefreshFeedsUseCase refreshFeedsUseCase;
    private final AskAiUseCase askAiUseCase;

    private final CategoryManagement categoryManagement;
    private final FeedManagement feedManagement;

    private final FeedTreeBuilder treeBuilder;

    private RefreshResult lastResult;
    private List<FeedEntry> lastFilteredEntries = List.of();
    private boolean onlyNew = false;
    private String keyword = null;

    public FeedPresenter(FeedView view,
                         RefreshFeedsUseCase refreshFeedsUseCase,
                         AskAiUseCase askAiUseCase,
                         CategoryManagement categoryManagement,
                         FeedManagement feedManagement,
                         FeedTreeBuilder treeBuilder) {

        this.view = Objects.requireNonNull(view, "view must not be null");
        this.refreshFeedsUseCase = Objects.requireNonNull(refreshFeedsUseCase, "refreshFeedsUseCase must not be null");
        this.askAiUseCase = askAiUseCase; // optional
        this.categoryManagement = Objects.requireNonNull(categoryManagement, "categoryManagement must not be null");
        this.feedManagement = Objects.requireNonNull(feedManagement, "feedManagement must not be null");
        this.treeBuilder = Objects.requireNonNull(treeBuilder, "treeBuilder must not be null");
    }

    public void requestRefresh() {
        refreshFeedsUseCase.refresh();
    }

    public void onFeedsRefreshed(RefreshResult result) {
        this.lastResult = Objects.requireNonNull(result, "result must not be null");
        recomputeAndShow();
    }

    public void onFilterChanged(String keyword, boolean onlyNew) {
        this.keyword = normalize(keyword);
        this.onlyNew = onlyNew;
        recomputeAndShow();
    }

    public void onEntrySelected(FeedEntryVm vm) {
        view.showEntryHtml(FeedHtmlRenderer.fromVm(vm));
    }

    public void refreshView() {
        recomputeAndShow();
    }

    public void addCategory(String rawName) {
        categoryManagement.add(rawName);
        recomputeAndShow();
    }

    public void renameCategory(String categoryId, String rawNewName) {
        Objects.requireNonNull(categoryId, "categoryId must not be null");
        categoryManagement.rename(categoryId, rawNewName);
        recomputeAndShow();
    }

    public void removeCategory(String categoryId) {
        Objects.requireNonNull(categoryId, "categoryId must not be null");
        categoryManagement.remove(categoryId);
        recomputeAndShow();
    }

    public List<CategoryVm> getAllCategoryVms() {
        return categoryManagement.getAll().stream()
                .map(c -> new CategoryVm(c.id(), c.name(), List.of()))
                .toList();
    }

    public void moveFeedToCategory(String feedId, String targetCategoryId) {
        Objects.requireNonNull(feedId, "feedId must not be null");
        feedManagement.moveToCategory(feedId, targetCategoryId);
        recomputeAndShow();
    }

    public void addFeed(String url, String name, String categoryId) {
        feedManagement.add(url, name, categoryId);
        refreshFeedsUseCase.refresh();
    }

    public void removeFeed(String feedId) {
        Objects.requireNonNull(feedId, "feedId must not be null");
        feedManagement.remove(feedId);
        recomputeAndShow();
    }

    public List<FeedEntry> getEntriesForAi() {
        if (lastResult == null) return List.of();
        if (!lastFilteredEntries.isEmpty()) return lastFilteredEntries;
        return lastResult.allEntries();
    }

    public void onAskAi(String question) {
        String normalized = normalize(question);
        if (normalized == null) {
            return;
        }
        if (askAiUseCase == null) {
            view.showEntryHtml("<html><body><i>AI is not configured.</i></body></html>");
            return;
        }

        AiQueryRequest request = AiQueryRequest.builder()
                .question(normalized)
                .entries(getEntriesForAi())
                .build();

        String answer;
        try {
            answer = askAiUseCase.ask(request);
        } catch (Exception e) {
            answer = "[AI error] " + e.getMessage();
        }

        view.showEntryHtml(formatAiAnswerAsHtml(normalized, answer));
    }

    private String formatAiAnswerAsHtml(String question, String answer) {
        return """
            <html><body style='font-family:sans-serif;'>
            <h2>AI answer</h2>
            <p><b>Question:</b> %s</p>
            <hr/>
            <pre style='white-space: pre-wrap;'>%s</pre>
            </body></html>
            """.formatted(escapeHtml(question), escapeHtml(answer));
    }

    private static String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private void recomputeAndShow() {
        List<FeedSource> sources = feedManagement.getAllSources();
        List<Category> categories = categoryManagement.getAll();

        List<FeedEntry> baseEntries = (lastResult == null)
                ? List.of()
                : (onlyNew ? lastResult.newEntries() : lastResult.allEntries());

        List<FeedEntry> filtered = treeBuilder.filterEntries(baseEntries, keyword);
        this.lastFilteredEntries = filtered;

        FeedTreeVm treeVm = treeBuilder.buildTreeVm(categories, sources, filtered);
        view.showTree(treeVm);

        if (filtered.isEmpty()) {
            view.showNoNewsMessage("<html><body><i>No news for current filter.</i></body></html>");
        }
    }

    private static String normalize(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
