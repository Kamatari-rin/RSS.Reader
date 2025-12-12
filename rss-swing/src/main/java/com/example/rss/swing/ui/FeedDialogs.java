package com.example.rss.swing.ui;

import com.example.rss.ui.model.CategoryVm;
import com.example.rss.ui.model.FeedVm;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public final class FeedDialogs {

    private FeedDialogs() {}

    public record AddFeedInput(String url, String name) {}
    public record MoveToCategoryInput(String categoryId) {}

    public static AddFeedInput showAddFeed(Component parent) {
        JTextField urlField = new JTextField();
        JTextField nameField = new JTextField();

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Feed URL:"), gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(urlField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panel.add(new JLabel("Name (optional):"), gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(nameField, gbc);

        int result = JOptionPane.showConfirmDialog(
                parent,
                panel,
                "Add feed",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) return null;

        String url = trimToNull(urlField.getText());
        if (url == null) return null;

        String name = trimToNull(nameField.getText());
        return new AddFeedInput(url, name);
    }

    public static boolean confirmRemoveFeed(Component parent, FeedVm feedVm) {
        int confirm = JOptionPane.showConfirmDialog(
                parent,
                "Remove feed \"" + feedVm.name() + "\"?",
                "Confirm removal",
                JOptionPane.YES_NO_OPTION
        );
        return confirm == JOptionPane.YES_OPTION;
    }

    public static MoveToCategoryInput showMoveFeedToCategory(Component parent,
                                                             FeedVm feedVm,
                                                             List<CategoryVm> categories) {

        DefaultComboBoxModel<CategoryChoice> model = new DefaultComboBoxModel<>();
        model.addElement(new CategoryChoice(null, "Uncategorized"));
        for (CategoryVm cv : categories) {
            model.addElement(new CategoryChoice(cv.id(), cv.name()));
        }

        JComboBox<CategoryChoice> combo = new JComboBox<>(model);
        combo.setSelectedIndex(0);

        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.add(new JLabel("Move feed \"" + feedVm.name() + "\" to category:"), BorderLayout.NORTH);
        panel.add(combo, BorderLayout.CENTER);

        int result = JOptionPane.showConfirmDialog(
                parent,
                panel,
                "Move feed to category",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) return null;

        CategoryChoice choice = (CategoryChoice) combo.getSelectedItem();
        if (choice == null) return null;

        return new MoveToCategoryInput(choice.id);
    }

    public static String showAddCategory(Component parent) {
        return trimToNull(JOptionPane.showInputDialog(
                parent,
                "Category name:",
                "Add category",
                JOptionPane.QUESTION_MESSAGE
        ));
    }

    public static String showRenameCategory(Component parent, String currentName) {
        return trimToNull(JOptionPane.showInputDialog(
                parent,
                "New name for category:",
                currentName
        ));
    }

    public static boolean confirmRemoveCategory(Component parent, String name) {
        int confirm = JOptionPane.showConfirmDialog(
                parent,
                "Remove category \"" + name + "\"?\nFeeds will be moved to 'Uncategorized'.",
                "Confirm removal",
                JOptionPane.YES_NO_OPTION
        );
        return confirm == JOptionPane.YES_OPTION;
    }

    public static String showAskAi(Component parent) {
        return trimToNull(JOptionPane.showInputDialog(
                parent,
                "Ask AI about the current news:",
                "Ask AI",
                JOptionPane.QUESTION_MESSAGE
        ));
    }

    public static void warn(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.WARNING_MESSAGE);
    }

    public static void info(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    private static final class CategoryChoice {
        private final String id;
        private final String name;

        CategoryChoice(String id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override public String toString() { return name; }
    }

    private static String trimToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
