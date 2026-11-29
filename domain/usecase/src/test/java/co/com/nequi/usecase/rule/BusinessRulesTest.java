package co.com.nequi.usecase.rule;

import co.com.nequi.model.exception.BusinessErrorCode;
import co.com.nequi.model.exception.BusinessException;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;

class BusinessRulesTest {

    @Test
    void requireShouldCompleteWhenConditionIsTrue() {
        StepVerifier.create(BusinessRules.require(() -> Mono.just(true), BusinessErrorCode.FRANCHISE_NOT_FOUND))
                .verifyComplete();
    }

    @Test
    void requireShouldFailWithTheViolationWhenConditionIsFalse() {
        StepVerifier.create(BusinessRules.require(() -> Mono.just(false), BusinessErrorCode.FRANCHISE_NOT_FOUND))
                .expectErrorMatches(error -> isBusinessError(error, BusinessErrorCode.FRANCHISE_NOT_FOUND))
                .verify();
    }

    @Test
    void forbidShouldCompleteWhenConditionIsFalse() {
        StepVerifier.create(BusinessRules.forbid(() -> Mono.just(false), BusinessErrorCode.STORE_ALREADY_EXISTS))
                .verifyComplete();
    }

    @Test
    void forbidShouldFailWithTheViolationWhenConditionIsTrue() {
        StepVerifier.create(BusinessRules.forbid(() -> Mono.just(true), BusinessErrorCode.STORE_ALREADY_EXISTS))
                .expectErrorMatches(error -> isBusinessError(error, BusinessErrorCode.STORE_ALREADY_EXISTS))
                .verify();
    }

    @Test
    void shouldNotEvaluateTheConditionUntilSubscribed() {
        AtomicBoolean evaluated = new AtomicBoolean();

        Mono<Void> rule = BusinessRules.require(() -> {
            evaluated.set(true);
            return Mono.just(true);
        }, BusinessErrorCode.FRANCHISE_NOT_FOUND);

        assertThat(evaluated).isFalse();
        StepVerifier.create(rule).verifyComplete();
        assertThat(evaluated).isTrue();
    }

    private static boolean isBusinessError(Throwable error, BusinessErrorCode code) {
        return error instanceof BusinessException business && business.getErrorCode() == code;
    }
}
