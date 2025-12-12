package com.example.feedreader.rss.ui.nodes;

import com.example.feedreader.rss.ui.FeedUiActions;
import com.example.rss.ui.model.CategoryVm;
import com.example.rss.ui.model.FeedVm;
import org.openide.nodes.AbstractNode;
import org.openide.nodes.ChildFactory;
import org.openide.nodes.Children;
import org.openide.nodes.Node;
import org.openide.util.lookup.Lookups;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.util.List;

public class CategoryNode extends AbstractNode {

    private final CategoryVm category;
    private final FeedUiActions actions;

    public CategoryNode(CategoryVm category, FeedUiActions actions) {
        super(
                Children.create(new FeedChildren(category.feeds(), actions), true),
                Lookups.singleton(category)
        );
        this.category = category;
        this.actions = actions;
        setDisplayName(category.name());
    }

    public CategoryVm getCategory() {
        return category;
    }

    @Override
    public Action[] getActions(boolean context) {
        return new Action[]{
                new AbstractAction("Add feed here") {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        actions.uiAddFeedToCategory(category);
                    }
                },
                new AbstractAction("Rename category") {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        actions.uiRenameCategory(category);
                    }
                },
                new AbstractAction("Delete category") {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        actions.uiDeleteCategory(category);
                    }
                }
        };
    }

    private static class FeedChildren extends ChildFactory<FeedVm> {

        private final List<FeedVm> feeds;
        private final FeedUiActions actions;

        FeedChildren(List<FeedVm> feeds, FeedUiActions actions) {
            this.feeds = feeds;
            this.actions = actions;
        }

        @Override
        protected boolean createKeys(List<FeedVm> out) {
            out.addAll(feeds);
            return true;
        }

        @Override
        protected Node createNodeForKey(FeedVm feed) {
            return new FeedSourceNode(feed, actions);
        }
    }
}
