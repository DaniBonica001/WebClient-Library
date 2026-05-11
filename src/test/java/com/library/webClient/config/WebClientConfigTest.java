package com.library.webClient.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.netty.DisposableServer;
import reactor.netty.http.server.HttpServer;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class WebClientConfigTest {

    private WebClientConfig createConfig(String baseUrl) {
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
        return config;
    }

    @Test
    void buildWebClientReturnsConfiguredClient() {
        WebClientConfig config = createConfig("http://localhost");
        ObjectMapper objectMapper = new ObjectMapper();

        WebClient client = config.buildWebClient("test-app", objectMapper);

        assertNotNull(client);
    }

    @Test
    void buildWebClientWithInterceptorsReturnsConfiguredClient() {
        WebClientConfig config = createConfig("http://localhost");
        ObjectMapper objectMapper = new ObjectMapper();

        ExchangeFilterFunction filter = ExchangeFilterFunction.ofRequestProcessor(Mono::just);
        WebClient client = config.buildWebClient("test-app", objectMapper, List.of(filter));

        assertNotNull(client);
    }

    @Test
    void buildWebClientSslReturnsConfiguredClient() {
        WebClientConfig config = createConfig("http://localhost");
        ObjectMapper objectMapper = new ObjectMapper();

        WebClient client = config.buildWebClientSsl("test-app", objectMapper);

        assertNotNull(client);
    }

    @Test
    void buildWebClientSslWithInterceptorsReturnsConfiguredClient() {
        WebClientConfig config = createConfig("http://localhost");
        ObjectMapper objectMapper = new ObjectMapper();

        ExchangeFilterFunction filter = ExchangeFilterFunction.ofRequestProcessor(Mono::just);
        WebClient client = config.buildWebClientSsl("test-app", objectMapper, List.of(filter));

        assertNotNull(client);
    }

        @Test
        void changingBaseUrlSendsRequestsToDifferentServers() {
        DisposableServer server1 = HttpServer.create()
            .host("localhost")
            .port(0)
            .route(routes -> routes.get("/status", (req, res) ->
                res.sendString(Mono.just("ONE"))))
            .bindNow();

        DisposableServer server2 = HttpServer.create()
            .host("localhost")
            .port(0)
            .route(routes -> routes.get("/status", (req, res) ->
                res.sendString(Mono.just("TWO"))))
            .bindNow();

        try {
            WebClientConfig config1 = createConfig("http://localhost:" + server1.port());
            WebClientConfig config2 = createConfig("http://localhost:" + server2.port());
            ObjectMapper mapper = new ObjectMapper();

            WebClient client1 = config1.buildWebClient("test-app-1", mapper);
            WebClient client2 = config2.buildWebClient("test-app-2", mapper);

            String body1 = client1.get().uri("/status").retrieve()
                .bodyToMono(String.class).block(Duration.ofSeconds(5));
            String body2 = client2.get().uri("/status").retrieve()
                .bodyToMono(String.class).block(Duration.ofSeconds(5));

            assertEquals("ONE", body1);
            assertEquals("TWO", body2);
        } finally {
            server1.disposeNow();
            server2.disposeNow();
        }
        }
}
