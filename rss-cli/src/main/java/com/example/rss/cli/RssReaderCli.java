package com.example.rss.cli;

import com.example.rss.core.application.ai.AskAiUseCase;
import com.example.rss.core.application.feed.AddFeedUseCase;
import com.example.rss.core.application.feed.RefreshFeedsUseCase;
import com.example.rss.core.application.feed.RemoveFeedUseCase;
import com.example.rss.core.domain.AiQueryRequest;
import com.example.rss.core.domain.FeedEntry;
import com.example.rss.core.domain.RefreshResult;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

@Command(
        name = "rss-reader",
        mixinStandardHelpOptions = true,
        description = "Console RSS feed reader"
)
public class RssReaderCli implements Runnable {

    @Option(names = "--add", description = "Add RSS feed URL")
    private String addUrl;

    @Option(names = "--name", description = "Optional display name for --add")
    private String addName;

    @Option(names = "--remove", description = "Remove RSS feed URL")
    private String removeUrl;

    @Option(names = "--ask", description = "Ask AI a question about news")
    private String askQuestion;

    private final RefreshFeedsUseCase refreshFeedsUseCase;
    private final AddFeedUseCase addFeedUseCase;
    private final RemoveFeedUseCase removeFeedUseCase;
    private final AskAiUseCase askAiUseCase; // nullable

    public RssReaderCli(RefreshFeedsUseCase refreshFeedsUseCase,
                        AddFeedUseCase addFeedUseCase,
                        RemoveFeedUseCase removeFeedUseCase,
                        AskAiUseCase askAiUseCase) {
        this.refreshFeedsUseCase = refreshFeedsUseCase;
        this.addFeedUseCase = addFeedUseCase;
        this.removeFeedUseCase = removeFeedUseCase;
        this.askAiUseCase = askAiUseCase;
    }

    @Override
    public void run() {
        if (addUrl != null) {
            addFeedUseCase.add(addUrl, addName, null);
            System.out.println("Added RSS source: " + addUrl);
            return;
        }

        if (removeUrl != null) {
            removeFeedUseCase.remove(removeUrl);
            System.out.println("Removed RSS source: " + removeUrl);
            return;
        }

        if (askQuestion != null) {
            if (askAiUseCase == null) {
                System.out.println("AI is not configured. Run with AI enabled or configure Ollama.");
                return;
            }

            RefreshResult result = refreshFeedsUseCase.refresh();

            var request = AiQueryRequest.builder()
                    .question(askQuestion)
                    .entries(result.allEntries())
                    .maxTokens(512)
                    .temperature(0.3)
                    .build();

            String answer = askAiUseCase.ask(request);
            System.out.println("AI answer:\n" + answer);
            return;
        }

        RefreshResult result = refreshFeedsUseCase.refresh();

        printHeader(result);
        printEntries(result);
    }

    private void printHeader(RefreshResult result) {
        if (result.firstRun()) {
            System.out.println("First run. Showing all fetched news.");
        } else {
            System.out.println("Last run was: " + formatInstant(result.lastRun()));
            System.out.println("Showing news since last run up to now.");
        }
        System.out.println("New entries: " + result.newEntries().size());
        System.out.println();
    }

    private void printEntries(RefreshResult result) {
        if (result.newEntries().isEmpty()) {
            System.out.println("No new news.");
            return;
        }

        for (FeedEntry e : result.newEntries()) {
            System.out.println("- " + e.title());
            System.out.println("  Source: " + e.sourceUrl().value());
            System.out.println("  Date:   " + formatInstant(e.publishedAt()));
            if (e.hasLink()) {
                System.out.println("  Link:   " + e.link());
            }
            System.out.println();
        }
    }

    private static String formatInstant(Instant instant) {
        return ZonedDateTime.ofInstant(instant, ZoneOffset.UTC).toString();
    }

    public static void main(String[] args) {
        AppConfigCli config = new AppConfigCli(true);
        int exitCode = new CommandLine(
                new RssReaderCli(
                        config.refreshFeedsUseCase(),
                        config.addFeedUseCase(),
                        config.removeFeedUseCase(),
                        config.askAiUseCase()
                )
        ).execute(args);
        System.exit(exitCode);
    }
}
