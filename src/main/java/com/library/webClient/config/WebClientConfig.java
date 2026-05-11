package com.library.webClient.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.library.webClient.config.http.HttpConfig;
import com.library.webClient.config.interceptor.MdcFilter;
import com.library.webClient.config.interceptor.WebClientFilter;
import lombok.Data;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

/**
 * Configuration holder for building reactive {@link WebClient} instances
 * with shared connection pool and timeout settings.
 */
@Data
public class WebClientConfig {
    protected String baseUrl;
    protected int connectTimeout;
    protected int readTimeout;
    protected int writeTimeout;
    protected int maxRequest;
    protected int pendingAcquireTimeout;
    protected int pendingAcquireMaxCount;
    protected int maxIdleTime;
    protected int maxLifeTime;
    protected int evictInBackground;

    public WebClient buildWebClient(String appName, ObjectMapper objectMapper) {
        return this.getWebClient(appName, objectMapper).build();
    }

    public WebClient buildWebClient(String appName, ObjectMapper objectMapper, List<ExchangeFilterFunction> interceptors) {
        WebClient.Builder builder = this.getWebClient(appName, objectMapper);
        if (interceptors != null) {
            interceptors.forEach(builder::filter);
        }
        return builder.build();
    }

    public WebClient buildWebClientSsl(String appName, ObjectMapper objectMapper) {
        return this.getWebClientSsl(appName, objectMapper).build();
    }

    public WebClient buildWebClientSsl(String appName, ObjectMapper objectMapper, List<ExchangeFilterFunction> interceptors) {
        WebClient.Builder builder = this.getWebClientSsl(appName, objectMapper);
        if (interceptors != null) {
            interceptors.forEach(builder::filter);
        }
        return builder.build();
    }

    public static WebClientConfig from(WebClientProperties.Client client) {
        WebClientConfig config = new WebClientConfig();
        config.setBaseUrl(client.getBaseUrl());
        config.setConnectTimeout(client.getConnectTimeout());
        config.setReadTimeout(client.getReadTimeout());
        config.setWriteTimeout(client.getWriteTimeout());
        config.setMaxRequest(client.getMaxRequest());
        config.setPendingAcquireTimeout(client.getPendingAcquireTimeout());
        config.setPendingAcquireMaxCount(client.getPendingAcquireMaxCount());
        config.setMaxIdleTime(client.getMaxIdleTime());
        config.setMaxLifeTime(client.getMaxLifeTime());
        config.setEvictInBackground(client.getEvictInBackground());
        return config;
    }

    private WebClient.Builder getWebClient(String appName, ObjectMapper objectMapper) {
        return this.defaultConfigWebClient(objectMapper)
                .clientConnector(HttpConfig.buildHttpClient(
                        appName,
                        this.maxRequest,
                        this.connectTimeout,
                        this.readTimeout,
                        this.writeTimeout,
                        this.pendingAcquireTimeout,
                        this.pendingAcquireMaxCount,
                        this.maxIdleTime,
                        this.maxLifeTime,
                        this.evictInBackground
                ));
    }

    private WebClient.Builder getWebClientSsl(String appName, ObjectMapper objectMapper) {
        return this.defaultConfigWebClient(objectMapper)
                .clientConnector(HttpConfig.buildHttpClientSsl(
                        appName,
                        this.maxRequest,
                        this.connectTimeout,
                        this.readTimeout,
                        this.writeTimeout,
                        this.pendingAcquireTimeout,
                        this.pendingAcquireMaxCount,
                        this.maxIdleTime,
                        this.maxLifeTime,
                        this.evictInBackground
                ));
    }

    private WebClient.Builder defaultConfigWebClient(ObjectMapper objectMapper) {
        validate();
        // Ensure the provided ObjectMapper is fully configured (modules, etc.)
        objectMapper.findAndRegisterModules();

        // Use Spring's default JSON codecs (which already integrate with Jackson),
        // avoiding direct use of deprecated Jackson2Json* types.
        ExchangeStrategies strategies = ExchangeStrategies.withDefaults();

        return WebClient.builder()
                .baseUrl(this.baseUrl)
                .exchangeStrategies(strategies)
                .defaultHeaders(httpHeaders -> {
                    httpHeaders.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
                    httpHeaders.add(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE);
                })
                .filters(exchangeFilterFunctions -> exchangeFilterFunctions.addAll(
                        List.of(new MdcFilter(), new WebClientFilter())
                ));
    }

    private void validate() {
        if (this.baseUrl == null || this.baseUrl.isBlank()) {
            throw new IllegalStateException("WebClientConfig baseUrl must not be null or empty");
        }
    }
}