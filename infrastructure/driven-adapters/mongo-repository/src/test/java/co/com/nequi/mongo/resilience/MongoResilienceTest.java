package co.com.nequi.mongo.resilience;

import co.com.nequi.model.exception.BusinessErrorCode;
import co.com.nequi.model.exception.BusinessException;
import co.com.nequi.model.exception.TechnicalErrorCode;
import co.com.nequi.model.exception.TechnicalException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

import static co.com.nequi.mongo.resilience.MongoResilienceFixture.MAX_ATTEMPTS;
import static co.com.nequi.mongo.resilience.MongoResilienceFixture.MINIMUM_NUMBER_OF_CALLS;
import static co.com.nequi.mongo.resilience.MongoResilienceFixture.TIMEOUT;
import static org.assertj.core.api.Assertions.assertThat;

class MongoResilienceTest {

    private final AtomicInteger subscriptions = new AtomicInteger();

    private MongoResilience resilience;

    @BeforeEach
    void setUp() {
        resilience = MongoResilienceFixture.mongoResilience();
    }

    @Test
    void shouldRetryATransientFailureAndReturnTheValue() {
        Mono<String> failsOnce = Mono.fromSupplier(subscriptions::incrementAndGet)
                .filter(attempt -> attempt > 1)
                .map(attempt -> "value")
                .switchIfEmpty(Mono.error(() -> new DataAccessResourceFailureException("connection reset")));

        StepVerifier.create(resilience.withRetry(failsOnce))
                .expectNext("value")
                .verifyComplete();

        assertThat(subscriptions).hasValue(2);
    }

    @Test
    void shouldGiveUpAfterTheMaximumAttemptsAsServiceUnavailable() {
        StepVerifier.create(resilience.withRetry(failing()))
                .expectErrorMatches(error -> isTechnicalError(error, TechnicalErrorCode.SERVICE_UNAVAILABLE)
                        && error.getCause() instanceof DataAccessResourceFailureException)
                .verify();

        assertThat(subscriptions).hasValue(MAX_ATTEMPTS);
    }

    @Test
    void shouldTranslateASlowOperationIntoTimeout() {
        Mono<String> slow = Mono.just("late").delayElement(TIMEOUT.multipliedBy(5));

        StepVerifier.create(resilience.withoutRetry(slow))
                .expectErrorMatches(error -> isTechnicalError(error, TechnicalErrorCode.TIMEOUT)
                        && error.getCause() instanceof TimeoutException)
                .verify(Duration.ofSeconds(5));
    }

    @Test
    void shouldNotRetryWhenRetryIsNotRequested() {
        StepVerifier.create(resilience.withoutRetry(failing()))
                .expectErrorMatches(error -> isTechnicalError(error, TechnicalErrorCode.SERVICE_UNAVAILABLE))
                .verify();

        assertThat(subscriptions).hasValue(1);
    }

    @Test
    void shouldPropagateBusinessErrorsWithoutRetryingThem() {
        Mono<String> duplicated = Mono.defer(() -> {
            subscriptions.incrementAndGet();
            return Mono.error(new BusinessException(BusinessErrorCode.FRANCHISE_ALREADY_EXISTS));
        });

        StepVerifier.create(resilience.withRetry(duplicated))
                .expectErrorMatches(error -> error instanceof BusinessException business
                        && business.getErrorCode() == BusinessErrorCode.FRANCHISE_ALREADY_EXISTS)
                .verify();

        assertThat(subscriptions).hasValue(1);
    }

    @Test
    void shouldNotOpenTheCircuitBecauseOfBusinessErrors() {
        Flux.range(0, MINIMUM_NUMBER_OF_CALLS * 2)
                .concatMap(attempt -> resilience.withoutRetry(
                                Mono.<String>error(new BusinessException(BusinessErrorCode.STORE_NOT_FOUND)))
                        .onErrorResume(BusinessException.class, error -> Mono.empty()))
                .as(StepVerifier::create)
                .verifyComplete();

        StepVerifier.create(resilience.withoutRetry(Mono.just("value")))
                .expectNext("value")
                .verifyComplete();
    }

    @Test
    void shouldOpenTheCircuitAfterRepeatedFailuresAndStopCallingTheDatabase() {
        Flux.range(0, MINIMUM_NUMBER_OF_CALLS)
                .concatMap(attempt -> resilience.withoutRetry(failing())
                        .onErrorResume(TechnicalException.class, error -> Mono.empty()))
                .as(StepVerifier::create)
                .verifyComplete();
        int callsBeforeOpening = subscriptions.get();

        StepVerifier.create(resilience.withRetry(failing()))
                .expectErrorMatches(error -> isTechnicalError(error, TechnicalErrorCode.SERVICE_UNAVAILABLE)
                        && error.getCause() instanceof CallNotPermittedException)
                .verify();

        assertThat(subscriptions).hasValue(callsBeforeOpening);
    }

    @Test
    void shouldProtectStreamsWithoutRetryingThem() {
        StepVerifier.create(resilience.withoutRetry(Flux.just("first", "second")))
                .expectNext("first", "second")
                .verifyComplete();

        Flux<String> brokenStream = Flux.defer(() -> {
            subscriptions.incrementAndGet();
            return Flux.concat(Flux.just("first"), Flux.error(new DataAccessResourceFailureException("cursor lost")));
        });

        StepVerifier.create(resilience.withoutRetry(brokenStream))
                .expectNext("first")
                .expectErrorMatches(error -> isTechnicalError(error, TechnicalErrorCode.SERVICE_UNAVAILABLE))
                .verify();

        assertThat(subscriptions).hasValue(1);
    }

    private Mono<String> failing() {
        return Mono.defer(() -> {
            subscriptions.incrementAndGet();
            return Mono.error(new DataAccessResourceFailureException("connection refused"));
        });
    }

    private static boolean isTechnicalError(Throwable error, TechnicalErrorCode code) {
        return error instanceof TechnicalException technical && technical.getErrorCode() == code;
    }
}
