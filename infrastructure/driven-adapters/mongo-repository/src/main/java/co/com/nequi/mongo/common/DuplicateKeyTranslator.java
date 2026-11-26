package co.com.nequi.mongo.common;

import co.com.nequi.model.exception.BusinessErrorCode;
import co.com.nequi.model.exception.BusinessException;
import org.springframework.dao.DuplicateKeyException;
import reactor.core.publisher.Mono;

import java.util.function.Function;

public final class DuplicateKeyTranslator {

    private DuplicateKeyTranslator() {
    }

    public static <T> Function<Mono<T>, Mono<T>> toBusinessError(BusinessErrorCode violation) {
        return insertion -> insertion.onErrorMap(DuplicateKeyException.class,
                duplicate -> new BusinessException(violation));
    }
}
