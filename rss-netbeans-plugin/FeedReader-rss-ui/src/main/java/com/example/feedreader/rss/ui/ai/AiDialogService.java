package com.example.feedreader.rss.ui.ai;

import com.example.rss.core.application.ai.AskAiUseCase;
import com.example.rss.core.domain.AiQueryRequest;
import com.example.rss.core.domain.FeedEntry;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executor;

public final class AiDialogService {

    private final Component parent;
    private final AskAiUseCase askAiUseCase; // nullable
    private final Executor backgroundExecutor;

    public AiDialogService(Component parent, AskAiUseCase askAiUseCase, Executor backgroundExecutor) {
        this.parent = Objects.requireNonNull(parent, "parent must not be null");
        this.askAiUseCase = askAiUseCase; // optional
        this.backgroundExecutor = Objects.requireNonNull(backgroundExecutor, "backgroundExecutor must not be null");
    }

    public void askAboutNews(List<FeedEntry> entriesForAi) {
        if (askAiUseCase == null) {
            JOptionPane.showMessageDialog(parent, "AI is not configured.", "AI", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (entriesForAi == null || entriesForAi.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "No news for AI to analyze.", "AI", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JTextArea questionArea = new JTextArea(6, 50);
        questionArea.setLineWrap(true);
        questionArea.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(questionArea);

        int res = JOptionPane.showConfirmDialog(
                parent,
                scroll,
                "Ask AI about news",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );
        if (res != JOptionPane.OK_OPTION) return;

        String question = questionArea.getText();
        if (question == null || question.isBlank()) return;

        setWaitCursor(true);

        backgroundExecutor.execute(() -> {
            String answer;
            try {
                AiQueryRequest req = AiQueryRequest.builder()
                        .question(question.trim())
                        .entries(entriesForAi)
                        .maxTokens(512)
                        .temperature(0.3)
                        .build();

                answer = askAiUseCase.ask(req);
            } catch (Exception ex) {
                answer = "[AI error] " + ex.getMessage();
            }

            final String finalAnswer = answer;
            SwingUtilities.invokeLater(() -> {
                setWaitCursor(false);
                showAiAnswerDialog(question.trim(), finalAnswer);
            });
        });
    }

    private void setWaitCursor(boolean waiting) {
        if (parent instanceof JComponent jc) {
            jc.setCursor(waiting
                    ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR)
                    : Cursor.getDefaultCursor());
        }
    }

    private void showAiAnswerDialog(String question, String answer) {
        JTextArea area = new JTextArea(18, 70);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);

        area.setText("Question:\n" + question + "\n\nAnswer:\n" + answer);

        JScrollPane scroll = new JScrollPane(area);

        JOptionPane.showMessageDialog(
                parent,
                scroll,
                "AI answer",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
