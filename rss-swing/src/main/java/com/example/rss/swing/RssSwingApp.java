package com.example.rss.swing;

import com.example.rss.core.event.FeedsRefreshedEvent;
import com.example.rss.swing.config.AppConfigSwing;
import com.example.rss.ui.presenter.FeedPresenter;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;

public class RssSwingApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FlatLightLaf.setup();

            boolean useAi = true;

            AppConfigSwing config = AppConfigSwing.defaultConfig(useAi);

            SwingFeedView view = new SwingFeedView();
            FeedPresenter presenter = config.createPresenter(view);
            view.setPresenter(presenter);

            config.eventBus().subscribe(
                    FeedsRefreshedEvent.class,
                    e -> SwingUtilities.invokeLater(() -> presenter.onFeedsRefreshed(e.result()))
            );

            view.setVisible(true);

            Thread.ofVirtual().start(presenter::requestRefresh);
        });
    }
}
