package com.library.webClient.config.interceptor;

import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;


import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MdcFilterTest {

    @Test
    void addsCorrelationIdHeaderWhenPresentInMdc() {
        MdcFilter filter = new MdcFilter();
        MDC.put(MdcFilter.CORRELATION_ID_KEY, "corr-123");

        AtomicReference<String> headerValue = new AtomicReference<>();

        ClientRequest request = ClientRequest.create(HttpMethod.GET, URI.create("http://localhost"))
                .build();

        ExchangeFunction next = req -> {
            headerValue.set(req.headers().getFirst(MdcFilter.CORRELATION_ID_HEADER));
            return Mono.just(ClientResponse.create(HttpStatusCode.valueOf(200)).build());
        };

        try {
            filter.filter(request, next).block();
            assertEquals("corr-123", headerValue.get());
        } finally {
            MDC.clear();
        }
    }

    @Test
    void doesNotAddCorrelationIdHeaderWhenMissingFromMdc() {
        MdcFilter filter = new MdcFilter();

        AtomicReference<String> headerValue = new AtomicReference<>();

        ClientRequest request = ClientRequest.create(HttpMethod.GET, URI.create("http://localhost"))
                .build();

        ExchangeFunction next = req -> {
            headerValue.set(req.headers().getFirst(MdcFilter.CORRELATION_ID_HEADER));
            return Mono.just(ClientResponse.create(HttpStatusCode.valueOf(200)).build());
        };

        filter.filter(request, next).block();

        assertNull(headerValue.get());
    }
}
