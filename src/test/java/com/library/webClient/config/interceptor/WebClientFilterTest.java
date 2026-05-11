package com.library.webClient.config.interceptor;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;


import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertTrue;

class WebClientFilterTest {

    @Test
    void delegatesToNextExchangeFunction() {
        WebClientFilter filter = new WebClientFilter();
        AtomicBoolean called = new AtomicBoolean(false);

        ClientRequest request = ClientRequest.create(HttpMethod.GET, URI.create("http://localhost"))
                .build();

        ExchangeFunction next = req -> {
            called.set(true);
            return Mono.just(ClientResponse.create(HttpStatusCode.valueOf(200)).build());
        };

        filter.filter(request, next).block();

        assertTrue(called.get());
    }
}
