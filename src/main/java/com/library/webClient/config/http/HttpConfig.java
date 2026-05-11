package com.library.webClient.config.http;

import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import lombok.experimental.UtilityClass;
import org.springframework.http.client.reactive.ClientHttpConnector;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import static io.netty.channel.ChannelOption.CONNECT_TIMEOUT_MILLIS;

/**
 * Factory for creating Reactor Netty based {@link ClientHttpConnector}
 * instances with shared connection pools and timeout settings.
 */
@UtilityClass
public class HttpConfig {

        public ClientHttpConnector buildHttpClient(final String appName,
                                                      final int maxRequest,
                                                      final int connectTimeout,
                                                      final int readTimeout,
                                                      final int writeTimeout,
                                                      final int pendingAcquireTimeout,
                                                      final int pendingAcquireMaxCount,
                                                      final int maxIdleTime,
                                                      final int maxLifeTime,
                                                      final int evictInBackground){
        HttpClient httpClient = getDefaultHttpClient(appName, maxRequest, connectTimeout,
                readTimeout, writeTimeout, pendingAcquireTimeout, pendingAcquireMaxCount,
                maxIdleTime, maxLifeTime, evictInBackground);
        return new ReactorClientHttpConnector(httpClient);
    }

        public ClientHttpConnector buildHttpClientSsl(final String appName,
                                                      final int maxRequest,
                                                      final int connectTimeout,
                                                      final int readTimeout,
                                                      final int writeTimeout,
                                                      final int pendingAcquireTimeout,
                                                      final int pendingAcquireMaxCount,
                                                      final int maxIdleTime,
                                                      final int maxLifeTime,
                                                      final int evictInBackground){
        HttpClient httpClient = getDefaultHttpClientSsl(appName, maxRequest, connectTimeout,
                readTimeout, writeTimeout, pendingAcquireTimeout, pendingAcquireMaxCount,
                maxIdleTime, maxLifeTime, evictInBackground);
        return new ReactorClientHttpConnector(httpClient);
    }

        private HttpClient getDefaultHttpClient(final String appName,
                                                   final int maxRequest,
                                                   final int connectTimeout,
                                                   final int readTimeout,
                                                   final int writeTimeout,
                                                   final int pendingAcquireTimeout,
                                                   final int pendingAcquireMaxCount,
                                                   final int maxIdleTime,
                                                   final int maxLifeTime,
                                                   final int evictInBackground){
        ConnectionProvider provider = ConnectionProvider.builder(appName + "-pool")
                .pendingAcquireTimeout(Duration.ofMillis(pendingAcquireTimeout))
                .evictInBackground(Duration.ofMillis(evictInBackground))
                .maxIdleTime(Duration.ofMillis(maxIdleTime))
                .maxLifeTime(Duration.ofMillis(maxLifeTime))
                .maxConnections(maxRequest)
                .pendingAcquireMaxCount(pendingAcquireMaxCount)
                .build();

        return HttpClient.create(provider)
                .compress(true)
                .keepAlive(true)
                .option(CONNECT_TIMEOUT_MILLIS, connectTimeout)
                .doOnConnected(connection -> connection
                        .addHandlerLast(new ReadTimeoutHandler(readTimeout, TimeUnit.MILLISECONDS))
                        .addHandlerLast(new WriteTimeoutHandler(writeTimeout, TimeUnit.MILLISECONDS))
                );
    }

        private HttpClient getDefaultHttpClientSsl(final String appName,
                                                   final int maxRequest,
                                                   final int connectTimeout,
                                                   final int readTimeout,
                                                   final int writeTimeout,
                                                   final int pendingAcquireTimeout,
                                                   final int pendingAcquireMaxCount,
                                                   final int maxIdleTime,
                                                   final int maxLifeTime,
                                                   final int evictInBackground){
        return getDefaultHttpClient(
                appName, maxRequest, connectTimeout, readTimeout, writeTimeout,
                pendingAcquireTimeout, pendingAcquireMaxCount, maxIdleTime, maxLifeTime,
                evictInBackground
        ).secure();
    }
}