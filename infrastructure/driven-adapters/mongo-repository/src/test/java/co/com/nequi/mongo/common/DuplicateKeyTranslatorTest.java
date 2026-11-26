package co.com.nequi.mongo.common;

import co.com.nequi.model.exception.BusinessErrorCode;
import co.com.nequi.model.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DuplicateKeyException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class DuplicateKeyTranslatorTest {

    @Test
    void shouldTranslateDuplicateKeyIntoTheGivenBusinessError() {
        Mono<String> insertion = Mono.error(new DuplicateKeyException("E11000"));

        StepVerifier.create(insertion.transform(DuplicateKeyTranslator.toBusinessError(BusinessErrorCode.STORE_ALREADY_EXISTS)))
                .expectErrorMatches(error -> error instanceof BusinessException business
                        && business.getErrorCode() == BusinessErrorCode.STORE_ALREADY_EXISTS)
                .verify();
    }

    @Test
    void shouldKeepOtherErrorsUntouched() {
        Mono<String> insertion = Mono.error(new DataAccessResourceFailureException("connection refused"));

        StepVerifier.create(insertion.transform(DuplicateKeyTranslator.toBusinessError(BusinessErrorCode.STORE_ALREADY_EXISTS)))
                .expectError(DataAccessResourceFailureException.class)
                .verify();
    }

    @Test
    void shouldEmitTheInsertedValueWhenThereIsNoError() {
        StepVerifier.create(Mono.just("ok").transform(DuplicateKeyTranslator.toBusinessError(BusinessErrorCode.STORE_ALREADY_EXISTS)))
                .expectNext("ok")
                .verifyComplete();
    }
}
