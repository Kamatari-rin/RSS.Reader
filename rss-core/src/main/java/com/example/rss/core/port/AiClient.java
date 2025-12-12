package com.example.rss.core.port;

import com.example.rss.core.domain.AiQueryRequest;

public interface AiClient {

    String ask(AiQueryRequest request);
}
