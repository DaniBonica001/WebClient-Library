package com.library.webClient.config.http;

import org.junit.jupiter.api.Test;
import org.springframework.http.client.reactive.ClientHttpConnector;


import static org.junit.jupiter.api.Assertions.assertNotNull;

class HttpConfigTest {

    @Test
    void buildHttpClientCreatesNonNullConnector() {
        ClientHttpConnector connector = HttpConfig.buildHttpClient(
                "test-app",
                10,
                1000,
                2000,
                2000,
                500,
                100,
                60000,
                300000,
                60000
        );

        assertNotNull(connector);
    }

    @Test
    void buildHttpClientSslCreatesNonNullConnector() {
        ClientHttpConnector connector = HttpConfig.buildHttpClientSsl(
                "test-app-ssl",
                5,
                1500,
                2500,
                2500,
                400,
                50,
                30000,
                120000,
                30000
        );

        assertNotNull(connector);
    }
}
