package com.example.rss.swing.ui;

import com.example.rss.ui.model.CategoryVm;
import com.example.rss.ui.model.FeedEntryVm;
import com.example.rss.ui.model.FeedTreeVm;
import com.example.rss.ui.model.FeedVm;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import java.util.List;

public final class TreeSupport {

    private TreeSupport() {}

    public static DefaultTreeModel buildModel(FeedTreeVm treeVm) {
        DefaultMutableTreeNode root = new DefaultMutableTreeNode("ROOT");

        List<CategoryVm> categories = treeVm.categories();
        for (CategoryVm catVm : categories) {
            DefaultMutableTreeNode catNode = new DefaultMutableTreeNode(catVm);

            for (FeedVm feedVm : catVm.feeds()) {
                DefaultMutableTreeNode feedNode = new DefaultMutableTreeNode(feedVm);

                for (FeedEntryVm entryVm : feedVm.entries()) {
                    feedNode.add(new DefaultMutableTreeNode(entryVm));
                }

                catNode.add(feedNode);
            }

            root.add(catNode);
        }

        return new DefaultTreeModel(root);
    }

    public static void applyModel(JTree tree, DefaultTreeModel model) {
        tree.setModel(model);
        tree.setRootVisible(false);

        for (int i = 0; i < tree.getRowCount(); i++) {
            tree.expandRow(i);
        }
    }

    public static CategoryVm getSelectedCategoryVm(JTree tree) {
        DefaultMutableTreeNode node = selectedNode(tree);
        if (node == null) return null;

        Object user = node.getUserObject();
        if (user instanceof CategoryVm catVm) return catVm;

        DefaultMutableTreeNode parent = (DefaultMutableTreeNode) node.getParent();
        if (parent != null && parent.getUserObject() instanceof CategoryVm catVm2) return catVm2;

        return null;
    }

    public static FeedVm getSelectedFeedVm(JTree tree) {
        DefaultMutableTreeNode node = selectedNode(tree);
        if (node == null) return null;

        Object user = node.getUserObject();
        if (user instanceof FeedVm feedVm) return feedVm;

        if (user instanceof FeedEntryVm) {
            DefaultMutableTreeNode parent = (DefaultMutableTreeNode) node.getParent();
            if (parent != null && parent.getUserObject() instanceof FeedVm feedVm2) return feedVm2;
        }

        return null;
    }

    public static FeedEntryVm getSelectedEntryVm(JTree tree) {
        DefaultMutableTreeNode node = selectedNode(tree);
        if (node == null) return null;

        Object user = node.getUserObject();
        return (user instanceof FeedEntryVm vm) ? vm : null;
    }

    private static DefaultMutableTreeNode selectedNode(JTree tree) {
        Object comp = tree.getLastSelectedPathComponent();
        return (comp instanceof DefaultMutableTreeNode node) ? node : null;
    }
}
