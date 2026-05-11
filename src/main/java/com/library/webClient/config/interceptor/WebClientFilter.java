package com.library.webClient.config.interceptor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import reactor.core.publisher.Mono;

/**
 * Logging filter that records outbound HTTP requests and inbound
 * responses for troubleshooting and observability.
 */
@Slf4j
public class WebClientFilter implements ExchangeFilterFunction {

        @Override
        public Mono<ClientResponse> filter(ClientRequest request, ExchangeFunction next) {
        log.info(">>> HTTP Request: {} {}", request.method(), request.url());
        request.headers().forEach((name, values) ->
                values.forEach(value -> log.debug("Header: {}={}", name, value)));

        return next.exchange(request)
                .flatMap(response -> {
                    log.info("<<< HTTP Response: {} from {} {}",
                            response.statusCode(), request.method(), request.url());

                    response.headers().asHttpHeaders().forEach((name, values) ->
                            values.forEach(value -> log.debug("Response Header: {}={}", name, value)));

                    return Mono.just(response);
                })
                .doOnError(error -> log.error("!!! HTTP Error calling {}: {}",
                        request.url(), error.getMessage()));
    }
}