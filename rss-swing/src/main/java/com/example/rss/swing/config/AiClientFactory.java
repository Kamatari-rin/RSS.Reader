package com.example.rss.swing.config;

import com.example.rss.core.port.AiClient;
import com.example.rss.infra.ai.OllamaAiClient;

public final class AiClientFactory {

    private AiClientFactory() {}

    public static AiClient create(AiConfig config) {
        if (config == null || !config.enabled()) {
            return null;
        }
        return new OllamaAiClient(config.endpoint(), config.model());
    }
}
