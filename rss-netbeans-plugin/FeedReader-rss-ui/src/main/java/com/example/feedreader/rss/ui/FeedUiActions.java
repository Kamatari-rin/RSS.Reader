package com.example.feedreader.rss.ui;

import com.example.rss.ui.model.CategoryVm;
import com.example.rss.ui.model.FeedVm;

public interface FeedUiActions {

    void uiAddFeedToCategory(CategoryVm category);

    void uiRemoveFeed(FeedVm feed);

    void uiMoveFeedToCategory(FeedVm feed);

    void uiAddCategory();

    void uiRenameCategory(CategoryVm category);

    void uiDeleteCategory(CategoryVm category);
}
