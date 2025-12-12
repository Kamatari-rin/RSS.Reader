package com.example.feedreader.rss.ui.nodes;

import com.example.feedreader.rss.ui.FeedUiActions;
import com.example.rss.ui.model.FeedEntryVm;
import com.example.rss.ui.model.FeedVm;
import org.openide.nodes.AbstractNode;
import org.openide.nodes.ChildFactory;
import org.openide.nodes.Children;
import org.openide.nodes.Node;
import org.openide.util.lookup.Lookups;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.util.List;

public class FeedSourceNode extends AbstractNode {

    private final FeedVm feed;
    private final FeedUiActions actions;

    public FeedSourceNode(FeedVm feed, FeedUiActions actions) {
        super(
                Children.create(new FeedEntryChildren(feed.entries()), true),
                Lookups.singleton(feed)
        );
        this.feed = feed;
        this.actions = actions;

        setDisplayName(feed.name());
        setShortDescription(feed.id());
    }

    public FeedVm getFeed() {
        return feed;
    }

    @Override
    public Action[] getActions(boolean context) {
        return new Action[]{
                new AbstractAction("Remove feed") {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        actions.uiRemoveFeed(feed);
                    }
                },
                new AbstractAction("Move to category...") {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        actions.uiMoveFeedToCategory(feed);
                    }
                }
        };
    }

    private static class FeedEntryChildren extends ChildFactory<FeedEntryVm> {

        private final List<FeedEntryVm> entries;

        FeedEntryChildren(List<FeedEntryVm> entries) {
            this.entries = entries;
        }

        @Override
        protected boolean createKeys(List<FeedEntryVm> out) {
            out.addAll(entries);
            return true;
        }

        @Override
        protected Node createNodeForKey(FeedEntryVm entry) {
            return new FeedEntryNode(entry);
        }
    }
}
