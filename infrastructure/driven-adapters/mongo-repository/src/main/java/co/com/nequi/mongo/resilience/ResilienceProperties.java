package co.com.nequi.mongo.resilience;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "adapters.mongo.resilience")
public record ResilienceProperties(Duration timeout, Retry retry, CircuitBreaker circuitBreaker) {

    public record Retry(int maxAttempts, Duration initialBackoff, double backoffMultiplier) {
    }

    public record CircuitBreaker(
            int slidingWindowSize,
            int minimumNumberOfCalls,
            float failureRateThreshold,
            Duration waitDurationInOpenState,
            int permittedNumberOfCallsInHalfOpenState) {
    }
}
