package com.example.feedreader.rss.ui;

import com.example.feedreader.rss.ui.ai.AiDialogService;
import com.example.rss.core.domain.FeedEntry;
import com.example.rss.ui.model.CategoryVm;
import com.example.rss.ui.model.FeedVm;
import com.example.rss.ui.presenter.FeedPresenter;
import org.openide.util.RequestProcessor;

import javax.swing.*;
import java.awt.*;
import java.util.List;

class NetBeansFeedUiActions implements FeedUiActions {

    private final FeedTopComponent parent;
    private final FeedPresenter presenter;
    private final AiDialogService aiDialogService;
    private final RequestProcessor rp;

    NetBeansFeedUiActions(FeedTopComponent parent,
                          FeedPresenter presenter,
                          AiDialogService aiDialogService,
                          RequestProcessor rp) {
        this.parent = parent;
        this.presenter = presenter;
        this.aiDialogService = aiDialogService;
        this.rp = rp;
    }

    @Override
    public void uiAddFeedToCategory(CategoryVm category) {
        AddFeedDialog.Result result = AddFeedDialog.showForCategory(parent, "Add Feed to", category.name());
        if (result == null) return;

        rp.post(() -> safeRunOnBg(() -> presenter.addFeed(result.url(), result.name(), category.id()),
                "Error while adding feed"));
    }

    @Override
    public void uiRemoveFeed(FeedVm feed) {
        int res = JOptionPane.showConfirmDialog(
                parent,
                "Do you really want to remove subscription:\n" + feed.name()
                        + "\n(" + feed.id() + ") ?",
                "Confirm remove",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (res != JOptionPane.YES_OPTION) return;

        try {
            presenter.removeFeed(feed.id());
        } catch (Exception ex) {
            showError("Error while removing feed:\n" + ex.getMessage(), "Error");
        }
    }

    @Override
    public void uiAddCategory() {
        String name = JOptionPane.showInputDialog(
                parent,
                "Category name:",
                "Add Category",
                JOptionPane.PLAIN_MESSAGE
        );
        if (name == null) return;

        try {
            presenter.addCategory(name);
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage(), "Error adding category");
        } catch (Exception ex) {
            showError("Unexpected error while adding category:\n" + ex.getMessage(),
                    "Error adding category");
        }
    }

    @Override
    public void uiRenameCategory(CategoryVm category) {
        String newName = (String) JOptionPane.showInputDialog(
                parent,
                "New name for category:",
                "Rename Category",
                JOptionPane.PLAIN_MESSAGE,
                null,
                null,
                category.name()
        );
        if (newName == null) return;

        try {
            presenter.renameCategory(category.id(), newName);
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage(), "Error renaming category");
        } catch (Exception ex) {
            showError("Unexpected error while renaming category:\n" + ex.getMessage(),
                    "Error renaming category");
        }
    }

    @Override
    public void uiDeleteCategory(CategoryVm category) {
        int res = JOptionPane.showConfirmDialog(
                parent,
                "Do you really want to delete category:\n\"" + category.name() + "\" ?\n\n" +
                        "Feeds in this category will be moved to 'Uncategorized'.",
                "Delete Category",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (res != JOptionPane.YES_OPTION) return;

        try {
            presenter.removeCategory(category.id());
        } catch (Exception ex) {
            showError("Error while deleting category:\n" + ex.getMessage(), "Error");
        }
    }

    @Override
    public void uiMoveFeedToCategory(FeedVm feed) {
        List<CategoryVm> categories = presenter.getAllCategoryVms();

        DefaultComboBoxModel<Object> model = new DefaultComboBoxModel<>();
        model.addElement("(Uncategorized)");
        for (CategoryVm c : categories) model.addElement(c);

        JComboBox<Object> combo = new JComboBox<>(model);
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof CategoryVm c) setText(c.name());
                else setText(String.valueOf(value));
                return this;
            }
        });

        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.add(new JLabel("Move feed \"" + feed.name() + "\" to category:"), BorderLayout.NORTH);
        panel.add(combo, BorderLayout.CENTER);

        int res = JOptionPane.showConfirmDialog(
                parent,
                panel,
                "Move feed to category",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );
        if (res != JOptionPane.OK_OPTION) return;

        Object selected = combo.getSelectedItem();
        String targetCategoryId = (selected instanceof CategoryVm c) ? c.id() : null;

        try {
            presenter.moveFeedToCategory(feed.id(), targetCategoryId);
        } catch (Exception ex) {
            showError("Error while moving feed:\n" + ex.getMessage(), "Error");
        }
    }

    void onAddFeed() {
        AddFeedDialog.Result result = AddFeedDialog.show(parent, "Add Feed");
        if (result == null) return;

        rp.post(() -> safeRunOnBg(() -> presenter.addFeed(result.url(), result.name(), null),
                "Error while adding feed"));
    }

    void onRemoveFeed() {
        FeedVm feedVm = parent.getSelectedFeedVm();
        if (feedVm == null) {
            JOptionPane.showMessageDialog(
                    parent,
                    "No feed selected. Please select a feed in the tree.",
                    "Remove Feed",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }
        uiRemoveFeed(feedVm);
    }

    void onAskAi() {
        aiDialogService.askAboutNews(presenter.getEntriesForAi());
    }

    private void safeRunOnBg(Runnable action, String title) {
        try {
            action.run();
        } catch (Exception ex) {
            SwingUtilities.invokeLater(() ->
                    showError(title + ":\n" + ex.getMessage(), "Error"));
        }
    }

    private void showError(String msg, String title) {
        JOptionPane.showMessageDialog(parent, msg, title, JOptionPane.ERROR_MESSAGE);
    }
}
