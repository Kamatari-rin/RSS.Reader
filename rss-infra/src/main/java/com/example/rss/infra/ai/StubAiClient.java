package com.example.rss.infra.ai;

import com.example.rss.core.domain.FeedEntry;
import com.example.rss.core.port.AiClient;
import com.example.rss.core.domain.AiQueryRequest;

import java.util.stream.Collectors;

public class StubAiClient implements AiClient {

    @Override
    public String ask(AiQueryRequest request) {
        String titlesSummary = request.entries().stream()
                .limit(5)
                .map(FeedEntry::title)
                .collect(Collectors.joining("\n - ", " - ", ""));

        return """
                [Stub AI response]
                Question: %s

                I see %d news items.
                Here are some titles:
                %s

                (In real implementation this would be answered by Ollama.)
                """.formatted(
                request.question(),
                request.entries().size(),
                request.entries().isEmpty() ? " - (no entries)" : titlesSummary
        );
    }
}
