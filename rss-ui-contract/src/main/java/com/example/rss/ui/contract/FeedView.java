package com.example.rss.ui.contract;

import com.example.rss.ui.model.FeedTreeVm;

public interface FeedView {

    void showTree(FeedTreeVm tree);

    void showNoNewsMessage(String html);

    void showEntryHtml(String html);
}
