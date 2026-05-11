package com.library.webClient.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class WebClientConfigValidationTest {

    @Test
    void buildWebClientFailsWhenBaseUrlMissing() {
        WebClientConfig config = new WebClientConfig();
        config.setBaseUrl(null);

        assertThrows(IllegalStateException.class,
                () -> config.buildWebClient("test-app", new ObjectMapper()));
    }

    @Test
    void buildWebClientFailsWhenBaseUrlBlank() {
        WebClientConfig config = new WebClientConfig();
        config.setBaseUrl("   ");

        assertThrows(IllegalStateException.class,
                () -> config.buildWebClient("test-app", new ObjectMapper()));
    }
}
