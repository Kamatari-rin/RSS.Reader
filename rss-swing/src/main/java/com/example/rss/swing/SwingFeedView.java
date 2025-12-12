package com.example.rss.swing;

import com.example.rss.swing.ui.FeedDialogs;
import com.example.rss.swing.ui.TreeSupport;
import com.example.rss.ui.contract.FeedView;
import com.example.rss.ui.model.CategoryVm;
import com.example.rss.ui.model.FeedEntryVm;
import com.example.rss.ui.model.FeedTreeVm;
import com.example.rss.ui.model.FeedVm;
import com.example.rss.ui.presenter.FeedPresenter;

import javax.swing.*;
import javax.swing.event.HyperlinkEvent;
import java.awt.*;
import java.net.URI;
import java.util.List;

public class SwingFeedView extends JFrame implements FeedView {

    private final JTree tree = new JTree();
    private final JEditorPane contentPane = new JEditorPane("text/html", "");
    private final JTextField filterField = new JTextField();
    private final JCheckBox onlyNewCheckbox = new JCheckBox("Only new");
    private final JButton refreshButton = new JButton("Refresh");

    private final JButton addFeedButton = new JButton("Add feed");
    private final JButton removeFeedButton = new JButton("Remove feed");
    private final JButton addCategoryButton = new JButton("Add category");
    private final JButton renameCategoryButton = new JButton("Rename category");
    private final JButton removeCategoryButton = new JButton("Remove category");
    private final JButton askAiButton = new JButton("Ask AI");
    private final JButton moveToCategoryButton = new JButton("Move to category");

    private FeedPresenter presenter;

    public SwingFeedView() {
        super("RSS Reader (Swing)");
        initUi();
    }

    public void setPresenter(FeedPresenter presenter) {
        this.presenter = presenter;
    }

    private void initUi() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        setJMenuBar(createMenuBar());

        tree.setRootVisible(false);
        tree.setShowsRootHandles(true);
        tree.addTreeSelectionListener(e -> {
            if (presenter == null) return;
            FeedEntryVm entry = TreeSupport.getSelectedEntryVm(tree);
            if (entry != null) presenter.onEntrySelected(entry);
        });

        JScrollPane treeScroll = new JScrollPane(tree);

        contentPane.setEditable(false);
        contentPane.setMargin(new Insets(8, 8, 8, 8));
        installHyperlinkSupport(contentPane);
        JScrollPane contentScroll = new JScrollPane(contentPane);

        treeScroll.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        contentScroll.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, treeScroll, contentScroll);
        split.setDividerLocation(300);
        split.setContinuousLayout(true);

        JPanel topPanel = buildTopPanel();

        add(topPanel, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);

        setSize(1200, 750);
        setLocationRelativeTo(null);
    }

    private JPanel buildTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JPanel filterPanel = new JPanel(new BorderLayout(5, 5));
        filterPanel.add(new JLabel("Filter:"), BorderLayout.WEST);
        filterPanel.add(filterField, BorderLayout.CENTER);
        filterPanel.add(onlyNewCheckbox, BorderLayout.EAST);
        topPanel.add(filterPanel, BorderLayout.WEST);

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        actionsPanel.add(refreshButton);
        actionsPanel.add(addFeedButton);
        actionsPanel.add(removeFeedButton);
        actionsPanel.add(moveToCategoryButton);
        actionsPanel.add(addCategoryButton);
        actionsPanel.add(renameCategoryButton);
        actionsPanel.add(removeCategoryButton);
        actionsPanel.add(askAiButton);
        topPanel.add(actionsPanel, BorderLayout.EAST);

        filterField.setPreferredSize(new Dimension(200, filterField.getPreferredSize().height));

        filterField.addActionListener(e -> applyFilter());
        onlyNewCheckbox.addActionListener(e -> applyFilter());

        refreshButton.addActionListener(e -> runAsync(() -> presenter.requestRefresh()));
        addFeedButton.addActionListener(e -> onAddFeed());
        removeFeedButton.addActionListener(e -> onRemoveFeed());
        moveToCategoryButton.addActionListener(e -> onMoveFeedToCategory());
        addCategoryButton.addActionListener(e -> onAddCategory());
        renameCategoryButton.addActionListener(e -> onRenameCategory());
        removeCategoryButton.addActionListener(e -> onRemoveCategory());
        askAiButton.addActionListener(e -> onAskAi());

        return topPanel;
    }

    private void applyFilter() {
        if (presenter == null) return;
        presenter.onFilterChanged(filterField.getText(), onlyNewCheckbox.isSelected());
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu appMenu = new JMenu("App");
        JMenuItem settingsItem = new JMenuItem("Settings");
        JMenuItem aboutItem = new JMenuItem("About");
        JMenuItem exitItem = new JMenuItem("Exit");

        settingsItem.addActionListener(e ->
                FeedDialogs.info(this, "Settings", "Settings are not implemented yet."));
        aboutItem.addActionListener(e ->
                FeedDialogs.info(this, "About", "RSS Reader\nSwing UI\n(c)"));
        exitItem.addActionListener(e -> System.exit(0));

        appMenu.add(settingsItem);
        appMenu.add(aboutItem);
        appMenu.addSeparator();
        appMenu.add(exitItem);

        JMenu rssMenu = new JMenu("RSS");
        JMenuItem addFeedItem = new JMenuItem("Add RSS Feed");
        JMenuItem removeFeedItem = new JMenuItem("Remove RSS Feed");
        JMenuItem moveFeedItem = new JMenuItem("Move feed to category");
        JMenuItem refreshFeedsItem = new JMenuItem("Refresh Feeds");

        addFeedItem.addActionListener(e -> onAddFeed());
        removeFeedItem.addActionListener(e -> onRemoveFeed());
        moveFeedItem.addActionListener(e -> onMoveFeedToCategory());
        refreshFeedsItem.addActionListener(e -> runAsync(() -> presenter.requestRefresh()));

        rssMenu.add(addFeedItem);
        rssMenu.add(removeFeedItem);
        rssMenu.add(moveFeedItem);
        rssMenu.addSeparator();
        rssMenu.add(refreshFeedsItem);

        menuBar.add(appMenu);
        menuBar.add(rssMenu);

        return menuBar;
    }

    private void onAddFeed() {
        if (presenter == null) return;

        var input = FeedDialogs.showAddFeed(this);
        if (input == null) return;

        runAsync(() -> presenter.addFeed(input.url(), input.name(), null));
    }

    private void onRemoveFeed() {
        if (presenter == null) return;

        FeedVm feedVm = TreeSupport.getSelectedFeedVm(tree);
        if (feedVm == null) {
            FeedDialogs.warn(this, "Remove feed",
                    "Please select a feed or an entry belonging to a feed.");
            return;
        }

        if (!FeedDialogs.confirmRemoveFeed(this, feedVm)) return;

        presenter.removeFeed(feedVm.id());
    }

    private void onMoveFeedToCategory() {
        if (presenter == null) return;

        FeedVm feedVm = TreeSupport.getSelectedFeedVm(tree);
        if (feedVm == null) {
            FeedDialogs.warn(this, "Move feed to category",
                    "Please select a feed or an entry belonging to a feed.");
            return;
        }

        List<CategoryVm> categories = presenter.getAllCategoryVms();
        var choice = FeedDialogs.showMoveFeedToCategory(this, feedVm, categories);
        if (choice == null) return;

        presenter.moveFeedToCategory(feedVm.id(), choice.categoryId());
    }

    private void onAddCategory() {
        if (presenter == null) return;

        String name = FeedDialogs.showAddCategory(this);
        if (name == null) return;

        presenter.addCategory(name);
    }

    private void onRenameCategory() {
        if (presenter == null) return;

        CategoryVm catVm = TreeSupport.getSelectedCategoryVm(tree);
        if (catVm == null || catVm.id() == null) { // null = Uncategorized в текущем VM
            FeedDialogs.warn(this, "Rename category",
                    "Please select a category (not 'Uncategorized').");
            return;
        }

        String newName = FeedDialogs.showRenameCategory(this, catVm.name());
        if (newName == null) return;

        presenter.renameCategory(catVm.id(), newName);
    }

    private void onRemoveCategory() {
        if (presenter == null) return;

        CategoryVm catVm = TreeSupport.getSelectedCategoryVm(tree);
        if (catVm == null || catVm.id() == null) {
            FeedDialogs.warn(this, "Remove category",
                    "Please select a category (not 'Uncategorized').");
            return;
        }

        if (!FeedDialogs.confirmRemoveCategory(this, catVm.name())) return;

        presenter.removeCategory(catVm.id());
    }

    private void onAskAi() {
        if (presenter == null) return;

        String q = FeedDialogs.showAskAi(this);
        if (q == null) return;

        runAsync(() -> presenter.onAskAi(q));
    }

    @Override
    public void showTree(FeedTreeVm treeVm) {
        var model = TreeSupport.buildModel(treeVm);
        TreeSupport.applyModel(tree, model);
    }

    @Override
    public void showNoNewsMessage(String html) {
        contentPane.setText(html);
    }

    @Override
    public void showEntryHtml(String html) {
        contentPane.setText(html);
    }

    private static void runAsync(Runnable task) {
        Thread.ofVirtual().start(task);
    }

    private static void installHyperlinkSupport(JEditorPane pane) {
        pane.addHyperlinkListener(e -> {
            if (e.getEventType() != HyperlinkEvent.EventType.ACTIVATED) return;
            if (!Desktop.isDesktopSupported()) return;

            try {
                URI uri = e.getURL() != null ? e.getURL().toURI() : null;
                if (uri != null) Desktop.getDesktop().browse(uri);
            } catch (Exception ignored) {

            }
        });
    }
}
