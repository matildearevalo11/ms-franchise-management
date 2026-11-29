package co.com.nequi.mongo.franchise;

import co.com.nequi.model.exception.BusinessErrorCode;
import co.com.nequi.model.exception.BusinessException;
import co.com.nequi.model.exception.TechnicalErrorCode;
import co.com.nequi.model.exception.TechnicalException;
import co.com.nequi.model.franchise.Franchise;
import co.com.nequi.mongo.resilience.MongoResilienceFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.reactivecommons.utils.ObjectMapperImp;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DuplicateKeyException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FranchiseRepositoryAdapterTest {

    private static final Franchise FRANCHISE = Franchise.builder().id("f1").name("Burger Town").build();
    private static final FranchiseDocument DOCUMENT = new FranchiseDocument("f1", "Burger Town", "burger town");

    @Mock
    private FranchiseMongoRepository repository;

    private FranchiseRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new FranchiseRepositoryAdapter(repository, new ObjectMapperImp(), MongoResilienceFixture.mongoResilience());
    }

    @Test
    void shouldInsertFranchiseWithNormalizedNameKey() {
        when(repository.insert(any(FranchiseDocument.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(adapter.create(FRANCHISE))
                .expectNext(FRANCHISE)
                .verifyComplete();

        verify(repository).insert(DOCUMENT);
    }

    @Test
    void shouldTranslateDuplicateKeyIntoBusinessError() {
        when(repository.insert(any(FranchiseDocument.class))).thenReturn(Mono.error(new DuplicateKeyException("E11000")));

        StepVerifier.create(adapter.create(FRANCHISE))
                .expectErrorMatches(error -> error instanceof BusinessException business
                        && business.getErrorCode() == BusinessErrorCode.FRANCHISE_ALREADY_EXISTS)
                .verify();
    }

    @Test
    void shouldCheckWhetherFranchiseExistsById() {
        when(repository.existsById("f1")).thenReturn(Mono.just(true));

        StepVerifier.create(adapter.existsById("f1"))
                .expectNext(true)
                .verifyComplete();
    }

    @Test
    void shouldUpdateFranchiseWithNormalizedNameKey() {
        when(repository.save(any(FranchiseDocument.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(adapter.update(FRANCHISE))
                .expectNext(FRANCHISE)
                .verifyComplete();

        verify(repository).save(DOCUMENT);
    }

    @Test
    void shouldTranslateDuplicateKeyWhileUpdatingIntoBusinessError() {
        when(repository.save(any(FranchiseDocument.class))).thenReturn(Mono.error(new DuplicateKeyException("E11000")));

        StepVerifier.create(adapter.update(FRANCHISE))
                .expectErrorMatches(error -> error instanceof BusinessException business
                        && business.getErrorCode() == BusinessErrorCode.FRANCHISE_ALREADY_EXISTS)
                .verify();
    }

    @Test
    void shouldCheckNameOfOtherFranchisesIgnoringCase() {
        when(repository.existsByNameKeyAndIdNot("burger town", "f1")).thenReturn(Mono.just(false));

        StepVerifier.create(adapter.existsByNameAndIdNot("Burger TOWN", "f1"))
                .expectNext(false)
                .verifyComplete();
    }

    @Test
    void shouldRetryReadsWhenTheDatabaseFailsTransiently() {
        AtomicInteger attempts = new AtomicInteger();
        when(repository.existsById("f1")).thenReturn(Mono.fromSupplier(attempts::incrementAndGet)
                .filter(attempt -> attempt > 1)
                .map(attempt -> true)
                .switchIfEmpty(Mono.error(() -> new DataAccessResourceFailureException("connection reset"))));

        StepVerifier.create(adapter.existsById("f1"))
                .expectNext(true)
                .verifyComplete();

        assertThat(attempts).hasValue(2);
    }

    @Test
    void shouldNotRetryInsertsAndReportTheServiceAsUnavailable() {
        AtomicInteger attempts = new AtomicInteger();
        when(repository.insert(any(FranchiseDocument.class))).thenReturn(Mono.defer(() -> {
            attempts.incrementAndGet();
            return Mono.error(new DataAccessResourceFailureException("connection refused"));
        }));

        StepVerifier.create(adapter.create(FRANCHISE))
                .expectErrorMatches(error -> error instanceof TechnicalException technical
                        && technical.getErrorCode() == TechnicalErrorCode.SERVICE_UNAVAILABLE)
                .verify();

        assertThat(attempts).hasValue(1);
    }

    @Test
    void shouldCheckNameIgnoringCase() {
        when(repository.existsByNameKey("burger town")).thenReturn(Mono.just(true));

        StepVerifier.create(adapter.existsByName("Burger TOWN"))
                .expectNext(true)
                .verifyComplete();
    }
}
