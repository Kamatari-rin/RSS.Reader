package com.example.feedreader.rss.ui.nodes;

import com.example.feedreader.rss.ui.FeedUiActions;
import com.example.rss.ui.model.CategoryVm;
import com.example.rss.ui.model.FeedTreeVm;
import org.openide.nodes.AbstractNode;
import org.openide.nodes.ChildFactory;
import org.openide.nodes.Children;
import org.openide.nodes.Node;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.util.List;

public class CategoryRootNode extends AbstractNode {

    private final FeedUiActions actions;

    public CategoryRootNode(FeedTreeVm tree, FeedUiActions actions) {
        super(Children.create(new CategoryChildren(tree.categories(), actions), true));
        this.actions = actions;
        setDisplayName("Feeds");
    }

    @Override
    public Action[] getActions(boolean context) {
        return new Action[]{
                new AbstractAction("Add category") {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        actions.uiAddCategory();
                    }
                }
        };
    }

    private static class CategoryChildren extends ChildFactory<CategoryVm> {

        private final List<CategoryVm> categories;
        private final FeedUiActions actions;

        public CategoryChildren(List<CategoryVm> categories, FeedUiActions actions) {
            this.categories = categories;
            this.actions = actions;
        }

        @Override
        protected boolean createKeys(List<CategoryVm> toPopulate) {
            toPopulate.addAll(categories);
            return true;
        }

        @Override
        protected Node createNodeForKey(CategoryVm category) {
            return new CategoryNode(category, actions);
        }
    }
}
