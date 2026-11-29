package co.com.nequi.usecase.rule;

import co.com.nequi.model.exception.BusinessErrorCode;
import co.com.nequi.model.exception.BusinessException;
import reactor.core.publisher.Mono;

import java.util.function.Supplier;

public final class BusinessRules {

    private BusinessRules() {
    }

    public static Mono<Void> require(Supplier<Mono<Boolean>> condition, BusinessErrorCode violation) {
        return Mono.defer(condition)
                .filter(Boolean.TRUE::equals)
                .switchIfEmpty(Mono.error(() -> new BusinessException(violation)))
                .then();
    }

    public static Mono<Void> forbid(Supplier<Mono<Boolean>> condition, BusinessErrorCode violation) {
        return require(() -> condition.get().map(Boolean.FALSE::equals), violation);
    }
}
