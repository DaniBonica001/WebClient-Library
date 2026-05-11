package com.library.webClient.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.library.webClient.config.WebClientConfig;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

/**
 * Simple example demonstrating how a consumer can obtain and use a
 * configured WebClient from the library.
 */
public class ExampleWebClientUsage {

    private final WebClientConfig webClientConfig;
    private final ObjectMapper objectMapper;

    public ExampleWebClientUsage(WebClientConfig webClientConfig, ObjectMapper objectMapper) {
        this.webClientConfig = webClientConfig;
        this.objectMapper = objectMapper;
    }

    public Mono<String> fetchStatus(String appName) {
        WebClient client = webClientConfig.buildWebClient(appName, objectMapper);
        return client.get()
                .uri("/status")
                .retrieve()
                .bodyToMono(String.class)
                .timeout(Duration.ofSeconds(5));
    }
}
