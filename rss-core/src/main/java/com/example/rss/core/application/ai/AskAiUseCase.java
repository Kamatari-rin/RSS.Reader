package com.example.rss.core.application.ai;

import com.example.rss.core.domain.AiQueryRequest;
import com.example.rss.core.port.AiClient;

import java.util.Objects;

public class AskAiUseCase {

    private final AiClient aiClient;

    public AskAiUseCase(AiClient aiClient) {
        this.aiClient = Objects.requireNonNull(aiClient, "aiClient must not be null");
    }

    public String ask(AiQueryRequest request) {
        return aiClient.ask(request);
    }
}
