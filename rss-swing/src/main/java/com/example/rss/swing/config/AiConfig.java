package com.example.rss.swing.config;

import java.net.URI;

public record AiConfig(boolean enabled, URI endpoint, String model) {

    public static AiConfig disabled() {
        return new AiConfig(false, null, null);
    }

    public static AiConfig ollamaDefault() {
        return new AiConfig(true, URI.create("http://localhost:11434/api/generate"), "llama3");
    }
}
