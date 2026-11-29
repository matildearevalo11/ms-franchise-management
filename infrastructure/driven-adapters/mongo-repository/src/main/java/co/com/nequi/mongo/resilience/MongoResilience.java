package co.com.nequi.mongo.resilience;

import co.com.nequi.model.exception.BusinessException;
import co.com.nequi.model.exception.TechnicalErrorCode;
import co.com.nequi.model.exception.TechnicalException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.reactor.circuitbreaker.operator.CircuitBreakerOperator;
import io.github.resilience4j.reactor.retry.RetryOperator;
import io.github.resilience4j.reactor.timelimiter.TimeLimiterOperator;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.timelimiter.TimeLimiter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.concurrent.TimeoutException;

@Component
@RequiredArgsConstructor
public class MongoResilience {

    private final TimeLimiter mongoTimeLimiter;
    private final CircuitBreaker mongoCircuitBreaker;
    private final Retry mongoRetry;

    public <T> Mono<T> withRetry(Mono<T> operation) {
        return translateErrors(guard(operation).transformDeferred(RetryOperator.of(mongoRetry)));
    }

    public <T> Mono<T> withoutRetry(Mono<T> operation) {
        return translateErrors(guard(operation));
    }

    public <T> Flux<T> withoutRetry(Flux<T> operation) {
        return operation
                .transformDeferred(TimeLimiterOperator.of(mongoTimeLimiter))
                .transformDeferred(CircuitBreakerOperator.of(mongoCircuitBreaker))
                .onErrorMap(TimeoutException.class, MongoResilience::timeout)
                .onErrorMap(MongoResilience::isUntranslated, MongoResilience::unavailable);
    }

    private <T> Mono<T> guard(Mono<T> operation) {
        return operation
                .transformDeferred(TimeLimiterOperator.of(mongoTimeLimiter))
                .transformDeferred(CircuitBreakerOperator.of(mongoCircuitBreaker));
    }

    private static <T> Mono<T> translateErrors(Mono<T> operation) {
        return operation
                .onErrorMap(TimeoutException.class, MongoResilience::timeout)
                .onErrorMap(MongoResilience::isUntranslated, MongoResilience::unavailable);
    }

    private static TechnicalException timeout(TimeoutException error) {
        return new TechnicalException(TechnicalErrorCode.TIMEOUT, error);
    }

    private static TechnicalException unavailable(Throwable error) {
        return new TechnicalException(TechnicalErrorCode.SERVICE_UNAVAILABLE, error);
    }

    private static boolean isUntranslated(Throwable error) {
        return !(error instanceof BusinessException) && !(error instanceof TechnicalException);
    }
}
