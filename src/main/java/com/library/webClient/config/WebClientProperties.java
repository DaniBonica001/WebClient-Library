package com.library.webClient.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.HashMap;
import java.util.Map;

/**
 * Configuration properties for defining per-service WebClient profiles.
 *
 * Example structure:
 *
 * <pre>
 * webclient.clients.example.base-url=https://api.example.local
 * webclient.clients.example.connect-timeout=1000
 * </pre>
 */
@Data
@ConfigurationProperties(prefix = "webclient")
public class WebClientProperties {

    private Map<String, Client> clients = new HashMap<>();

    @Data
    public static class Client {
        private String baseUrl;
        private int connectTimeout;
        private int readTimeout;
        private int writeTimeout;
        private int maxRequest;
        private int pendingAcquireTimeout;
        private int pendingAcquireMaxCount;
        private int maxIdleTime;
        private int maxLifeTime;
        private int evictInBackground;
    }
}
