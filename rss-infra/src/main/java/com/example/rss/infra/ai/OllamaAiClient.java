package com.example.rss.infra.ai;

import com.example.rss.core.domain.FeedEntry;
import com.example.rss.core.port.AiClient;
import com.example.rss.core.domain.AiQueryRequest;
import com.example.rss.infra.json.ObjectMapperFactory;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.stream.Collectors;

public class OllamaAiClient implements AiClient {

    private final HttpClient httpClient;
    private final ObjectMapper mapper;
    private final URI endpoint;
    private final String model;

    public OllamaAiClient(URI endpoint, String model) {
        this(HttpClient.newHttpClient(), ObjectMapperFactory.get(), endpoint, model);
    }

    public OllamaAiClient(HttpClient httpClient, ObjectMapper mapper, URI endpoint, String model) {
        this.httpClient = httpClient;
        this.mapper = mapper;
        this.endpoint = endpoint;
        this.model = model;
    }

    @Override
    public String ask(AiQueryRequest request) {
        try {
            String prompt = buildPrompt(request);

            var payload = mapper.createObjectNode();
            payload.put("model", model);
            payload.put("prompt", prompt);
            payload.put("stream", false);
            payload.put("num_predict", request.maxTokens());
            payload.put("temperature", request.temperature());

            String body = mapper.writeValueAsString(payload);

            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(endpoint)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                return "[AI error] HTTP " + response.statusCode() + ": " + response.body();
            }

            JsonNode json = mapper.readTree(response.body());
            JsonNode respNode = json.get("response");
            if (respNode == null) {
                return "[AI error] Unexpected response from Ollama: " + response.body();
            }
            return respNode.asText();

        } catch (Exception e) {
            return "[AI error] " + e.getMessage();
        }
    }

    private String buildPrompt(AiQueryRequest request) {
        String newsSummary = request.entries().stream()
                .limit(10)
                .map(this::formatEntry)
                .collect(Collectors.joining("\n"));

        String systemPrompt;
        if (isRussian(request.question())) {
            systemPrompt = """
            Ты — полезный помощник, который отвечает на вопросы по свежим новостям из RSS-лент.
            Отвечай кратко, точно и на русском языке. Ссылайся на конкретные новости при необходимости.
            """;
        } else {
            systemPrompt = """
            You are a helpful assistant that answers questions about recent RSS news.
            Provide a concise and accurate answer in the same language as the question.
            Refer to specific news where appropriate.
            """;
        }

        return """
            %s
            
            Вопрос пользователя: %s
            
            Вот несколько свежих новостей (используй при необходимости):
            %s
            """
                .formatted(systemPrompt, request.question(), newsSummary);
    }

    private boolean isRussian(String text) {
        if (text == null || text.isBlank()) return false;
        return text.matches(".*[а-яА-ЯёЁ].*");
    }

    private String formatEntry(FeedEntry e) {
        return "- [" + e.publishedAt() + "] " + e.title() + " (" + e.link() + ")";
    }
}
