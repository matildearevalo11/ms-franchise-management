package co.com.nequi.mongo.store;

import co.com.nequi.model.exception.BusinessErrorCode;
import co.com.nequi.model.exception.BusinessException;
import co.com.nequi.model.store.Store;
import co.com.nequi.mongo.resilience.MongoResilienceFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.reactivecommons.utils.ObjectMapperImp;
import org.springframework.dao.DuplicateKeyException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StoreRepositoryAdapterTest {

    private static final Store STORE = Store.builder().id("b1").name("Downtown").franchiseId("f1").build();
    private static final StoreDocument DOCUMENT = new StoreDocument("b1", "Downtown", "downtown", "f1");

    @Mock
    private StoreMongoRepository repository;

    private StoreRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new StoreRepositoryAdapter(repository, new ObjectMapperImp(), MongoResilienceFixture.mongoResilience());
    }

    @Test
    void shouldFindTheStoresOfTheFranchiseSortedByNameKey() {
        when(repository.findByFranchiseIdOrderByNameKeyAsc("f1")).thenReturn(Flux.just(DOCUMENT));

        StepVerifier.create(adapter.findByFranchiseIdSortedByName("f1"))
                .expectNext(STORE)
                .verifyComplete();
    }

    @Test
    void shouldInsertStoreWithNormalizedNameKey() {
        when(repository.insert(any(StoreDocument.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(adapter.create(STORE))
                .expectNext(STORE)
                .verifyComplete();

        verify(repository).insert(DOCUMENT);
    }

    @Test
    void shouldTranslateDuplicateKeyIntoBusinessError() {
        when(repository.insert(any(StoreDocument.class))).thenReturn(Mono.error(new DuplicateKeyException("E11000")));

        StepVerifier.create(adapter.create(STORE))
                .expectErrorMatches(error -> error instanceof BusinessException business
                        && business.getErrorCode() == BusinessErrorCode.STORE_ALREADY_EXISTS)
                .verify();
    }

    @Test
    void shouldUpdateStoreWithNormalizedNameKey() {
        when(repository.save(any(StoreDocument.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(adapter.update(STORE))
                .expectNext(STORE)
                .verifyComplete();

        verify(repository).save(DOCUMENT);
    }

    @Test
    void shouldTranslateDuplicateKeyWhileUpdatingIntoBusinessError() {
        when(repository.save(any(StoreDocument.class))).thenReturn(Mono.error(new DuplicateKeyException("E11000")));

        StepVerifier.create(adapter.update(STORE))
                .expectErrorMatches(error -> error instanceof BusinessException business
                        && business.getErrorCode() == BusinessErrorCode.STORE_ALREADY_EXISTS)
                .verify();
    }

    @Test
    void shouldCheckNameOfOtherStoresOfTheFranchiseIgnoringCase() {
        when(repository.existsByNameKeyAndFranchiseIdAndIdNot("downtown", "f1", "b1")).thenReturn(Mono.just(false));

        StepVerifier.create(adapter.existsByNameAndFranchiseIdAndIdNot("DownTown", "f1", "b1"))
                .expectNext(false)
                .verifyComplete();
    }

    @Test
    void shouldCheckWhetherTheStoreBelongsToTheFranchise() {
        when(repository.existsByIdAndFranchiseId("s1", "f1")).thenReturn(Mono.just(true));

        StepVerifier.create(adapter.existsByIdAndFranchiseId("s1", "f1"))
                .expectNext(true)
                .verifyComplete();
    }

    @Test
    void shouldCheckNameInsideTheFranchiseIgnoringCase() {
        when(repository.existsByNameKeyAndFranchiseId("downtown", "f1")).thenReturn(Mono.just(true));

        StepVerifier.create(adapter.existsByNameAndFranchiseId("DownTown", "f1"))
                .expectNext(true)
                .verifyComplete();
    }
}
