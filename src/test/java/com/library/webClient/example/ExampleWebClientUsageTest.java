package com.library.webClient.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.library.webClient.config.WebClientConfig;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import reactor.core.publisher.Mono;
import reactor.netty.DisposableServer;
import reactor.netty.http.server.HttpServer;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ExampleWebClientUsageTest {

    @Test
    void webClientCanCallStubbedEndpointWithCorrelationId() {
        AtomicReference<String> receivedCorrelationId = new AtomicReference<>();

        DisposableServer server = HttpServer.create()
                .host("localhost")
                .port(0)
                .route(routes -> routes.get("/status", (request, response) -> {
                    String header = request.requestHeaders().get("X-Correlation-Id");
                    receivedCorrelationId.set(header);
                    return response.sendString(Mono.just("OK"));
                }))
                .bindNow();

        try {
            String baseUrl = "http://localhost:" + server.port();

            WebClientConfig config = new WebClientConfig();
            config.setBaseUrl(baseUrl);
            config.setConnectTimeout(1000);
            config.setReadTimeout(2000);
            config.setWriteTimeout(2000);
            config.setMaxRequest(10);
            config.setPendingAcquireTimeout(500);
            config.setPendingAcquireMaxCount(100);
            config.setMaxIdleTime(60000);
            config.setMaxLifeTime(300000);
            config.setEvictInBackground(60000);

            ExampleWebClientUsage usage = new ExampleWebClientUsage(config, new ObjectMapper());

                MDC.put("correlationId", "test-correlation-id");
                String body = usage.fetchStatus("example-app")
                    .block(Duration.ofSeconds(5));

            assertNotNull(body);
            assertEquals("OK", body);
            assertEquals("test-correlation-id", receivedCorrelationId.get());
        } finally {
            MDC.clear();
            server.disposeNow();
        }
    }
}
