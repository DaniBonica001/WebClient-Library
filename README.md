# webClient Library

A Spring Boot WebFlux (Java 17) library that centralizes the creation
and configuration of reactive `WebClient` instances used for
microservice-to-microservice HTTP calls.

- **Purpose**: Remove repetitive HTTP client setup code in each service
  and provide consistent timeouts, connection pool settings, logging,
  and correlation handling.
- **Stack**: Java 17, Spring Boot 4.x (WebFlux), Reactor Netty, Gradle.
- **Quality Gate**: 100% automated test coverage enforced via JaCoCo.

## Getting Started

### 1. Add the dependency

In your Spring Boot microservice (Gradle), add this library as a
dependency:

```groovy
dependencies {
  implementation 'com.library:webClient:0.0.1-SNAPSHOT'
}
```

Adjust the version as the library evolves.

### 2. Configure a remote service

Define configuration for a remote service (for example in
`application.properties`) using the `webclient` prefix and a named
client profile:

```properties
webclient.clients.example.base-url=https://api.example.local
webclient.clients.example.connect-timeout=1000
webclient.clients.example.read-timeout=2000
webclient.clients.example.write-timeout=2000
webclient.clients.example.max-request=100
webclient.clients.example.pending-acquire-timeout=500
webclient.clients.example.pending-acquire-max-count=1000
webclient.clients.example.max-idle-time=60000
webclient.clients.example.max-life-time=300000
webclient.clients.example.evict-in-background=60000
```

### 3. Wire WebClientConfig

Create a configuration class that binds `WebClientProperties` and
builds a `WebClientConfig` for your named client:

```java
@Configuration
@EnableConfigurationProperties(WebClientProperties.class)
class ExampleConfiguration {

  @Bean
  WebClientConfig exampleWebClientConfig(WebClientProperties properties) {
    WebClientProperties.Client client = properties.getClients().get("example");
    return WebClientConfig.from(client);
  }
}
```

### 4. Call a remote endpoint

Use the provided example helper to obtain a configured `WebClient` and
call your remote service:

```java
@Service
class ExampleService {

  private final ExampleWebClientUsage exampleWebClientUsage;

  ExampleService(WebClientConfig config, ObjectMapper objectMapper) {
    this.exampleWebClientUsage = new ExampleWebClientUsage(config, objectMapper);
  }

  Mono<String> fetchStatus() {
    return exampleWebClientUsage.fetchStatus("example");
  }
}
```

## Example Usage

- Example code lives in
  `src/main/java/com/library/webClient/example/ExampleWebClientUsage.java`.
- The corresponding tests are in
  `src/test/java/com/library/webClient/example/ExampleWebClientUsageTest.java`.
- These demonstrate how to configure a named client via
  `WebClientProperties`, build a `WebClientConfig`, and call a remote
  `/status` endpoint.

## Implementation Notes

- Core configuration classes live under
  `src/main/java/com/library/webClient/config/`.
- All public types and methods are documented with JavaDoc.
- The test suite is designed to keep coverage at 100% and is enforced
  via JaCoCo (`./gradlew test`).
