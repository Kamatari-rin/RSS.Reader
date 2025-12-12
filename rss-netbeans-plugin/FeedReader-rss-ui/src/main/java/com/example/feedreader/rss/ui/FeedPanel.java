package com.example.feedreader.rss.ui;

import org.openide.explorer.view.BeanTreeView;

import javax.swing.*;
import java.awt.*;

public class FeedPanel extends JPanel {

    private final JTextField searchField = new JTextField(20);
    private final JCheckBox onlyNewCheckBox = new JCheckBox("Only new");
    private final JButton applyFilterButton = new JButton("Apply filter");
    private final JButton refreshButton = new JButton("Refresh");
    private final JButton addButton = new JButton("Add");
    private final JButton removeButton = new JButton("Remove");
    private final JButton askAiButton = new JButton("Ask AI");

    private Runnable onRefresh;
    private Runnable onAddFeed;
    private Runnable onRemoveFeed;
    private Runnable onAskAi;
    private Runnable onApplyFilter;

    public FeedPanel(BeanTreeView treeView, JEditorPane contentPane) {
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        topPanel.add(new JLabel("Search:"));
        topPanel.add(searchField);
        topPanel.add(onlyNewCheckBox);
        topPanel.add(applyFilterButton);
        topPanel.add(refreshButton);
        topPanel.add(addButton);
        topPanel.add(removeButton);
        topPanel.add(askAiButton);

        applyFilterButton.addActionListener(e -> run(onApplyFilter));
        refreshButton.addActionListener(e -> run(onRefresh));
        addButton.addActionListener(e -> run(onAddFeed));
        removeButton.addActionListener(e -> run(onRemoveFeed));
        askAiButton.addActionListener(e -> run(onAskAi));

        searchField.addActionListener(e -> run(onApplyFilter));

        treeView.setRootVisible(true);
        JScrollPane contentScroll = new JScrollPane(contentPane);
        contentPane.setMargin(new Insets(8, 8, 8, 8));

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                treeView,
                contentScroll
        );
        splitPane.setDividerLocation(300);
        splitPane.setContinuousLayout(true);

        add(topPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
    }

    private static void run(Runnable r) {
        if (r != null) r.run();
    }

    public void setOnRefresh(Runnable onRefresh) { this.onRefresh = onRefresh; }
    public void setOnAddFeed(Runnable onAddFeed) { this.onAddFeed = onAddFeed; }
    public void setOnRemoveFeed(Runnable onRemoveFeed) { this.onRemoveFeed = onRemoveFeed; }
    public void setOnAskAi(Runnable onAskAi) { this.onAskAi = onAskAi; }
    public void setOnApplyFilter(Runnable onApplyFilter) { this.onApplyFilter = onApplyFilter; }

    public String getSearchText() { return searchField.getText(); }
    public boolean isOnlyNew() { return onlyNewCheckBox.isSelected(); }
}
