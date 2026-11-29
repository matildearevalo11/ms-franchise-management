package co.com.nequi.mongo.resilience;

import co.com.nequi.model.exception.BusinessException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.core.IntervalFunction;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.timelimiter.TimeLimiter;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(ResilienceProperties.class)
public class ResilienceConfig {

    private static final String MONGODB = "mongodb";

    @Bean
    public TimeLimiter mongoTimeLimiter(ResilienceProperties properties) {
        return TimeLimiter.of(MONGODB, TimeLimiterConfig.custom()
                .timeoutDuration(properties.timeout())
                .build());
    }

    @Bean
    public Retry mongoRetry(ResilienceProperties properties) {
        ResilienceProperties.Retry retry = properties.retry();
        return Retry.of(MONGODB, RetryConfig.custom()
                .maxAttempts(retry.maxAttempts())
                .intervalFunction(IntervalFunction.ofExponentialBackoff(retry.initialBackoff(), retry.backoffMultiplier()))
                .ignoreExceptions(BusinessException.class, CallNotPermittedException.class)
                .build());
    }

    @Bean
    public CircuitBreaker mongoCircuitBreaker(ResilienceProperties properties) {
        ResilienceProperties.CircuitBreaker circuitBreaker = properties.circuitBreaker();
        return CircuitBreaker.of(MONGODB, CircuitBreakerConfig.custom()
                .slidingWindowType(CircuitBreakerConfig.SlidingWindowType.COUNT_BASED)
                .slidingWindowSize(circuitBreaker.slidingWindowSize())
                .minimumNumberOfCalls(circuitBreaker.minimumNumberOfCalls())
                .failureRateThreshold(circuitBreaker.failureRateThreshold())
                .waitDurationInOpenState(circuitBreaker.waitDurationInOpenState())
                .permittedNumberOfCallsInHalfOpenState(circuitBreaker.permittedNumberOfCallsInHalfOpenState())
                .ignoreExceptions(BusinessException.class)
                .build());
    }
}
