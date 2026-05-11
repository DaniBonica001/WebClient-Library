package com.library.webClient.config.interceptor;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * Simple MDC propagation filter that forwards selected MDC entries as
 * outbound HTTP headers (for example, a correlation identifier).
 */
@Slf4j
public class MdcFilter implements ExchangeFilterFunction {

    static final String CORRELATION_ID_KEY = "correlationId";
    static final String CORRELATION_ID_HEADER = "X-Correlation-Id";

    @Override
    public Mono<ClientResponse> filter(ClientRequest request, ExchangeFunction next) {
        Map<String, String> contextMap = MDC.getCopyOfContextMap();
        ClientRequest.Builder builder = ClientRequest.from(request);

        if (contextMap != null) {
            String correlationId = contextMap.get(CORRELATION_ID_KEY);
            if (correlationId != null && !correlationId.isEmpty()) {
                builder.header(CORRELATION_ID_HEADER, correlationId);
            }
        }

        ClientRequest decorated = builder.build();
        log.debug("Applying MDC filter for request to {}", decorated.url());
        return next.exchange(decorated);
    }
}
