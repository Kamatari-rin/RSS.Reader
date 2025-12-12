package com.example.feedreader.rss.ui;

import javax.swing.*;
import java.awt.*;

public final class AddFeedDialog {

    private AddFeedDialog() {}

    public record Result(String url, String name) {}

    public static Result show(Component parent, String title) {
        return showInternal(parent, title);
    }

    public static Result showForCategory(Component parent, String title, String categoryName) {
        String fullTitle = (categoryName != null && !categoryName.isBlank())
                ? title + " \"" + categoryName + "\""
                : title;
        return showInternal(parent, fullTitle);
    }

    private static Result showInternal(Component parent, String title) {
        JTextField urlField = new JTextField(30);
        JTextField nameField = new JTextField(30);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 4, 4, 4);
        gc.fill = GridBagConstraints.HORIZONTAL;

        gc.gridx = 0;
        gc.gridy = 0;
        panel.add(new JLabel("Feed URL:"), gc);

        gc.gridx = 1;
        panel.add(urlField, gc);

        gc.gridx = 0;
        gc.gridy = 1;
        panel.add(new JLabel("Name (optional):"), gc);

        gc.gridx = 1;
        panel.add(nameField, gc);

        while (true) {
            int res = JOptionPane.showConfirmDialog(
                    parent,
                    panel,
                    title,
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );
            if (res != JOptionPane.OK_OPTION) {
                return null;
            }

            String url = textOrNull(urlField.getText());
            if (url == null) {
                JOptionPane.showMessageDialog(
                        parent,
                        "Feed URL must not be empty.",
                        "Validation error",
                        JOptionPane.WARNING_MESSAGE
                );
                continue;
            }

            String name = textOrNull(nameField.getText());
            return new Result(url, name);
        }
    }

    private static String textOrNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
