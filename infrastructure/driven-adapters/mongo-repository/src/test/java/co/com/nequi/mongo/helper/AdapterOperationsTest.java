package co.com.nequi.mongo.helper;

import co.com.nequi.model.franchise.Franchise;
import co.com.nequi.mongo.franchise.FranchiseDocument;
import co.com.nequi.mongo.franchise.FranchiseMongoRepository;
import co.com.nequi.mongo.franchise.FranchiseRepositoryAdapter;
import co.com.nequi.mongo.resilience.MongoResilienceFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.reactivecommons.utils.ObjectMapperImp;
import org.springframework.data.domain.Example;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdapterOperationsTest {

    private static final Franchise ENTITY = Franchise.builder().id("f1").name("Burger Town").build();
    private static final FranchiseDocument DOCUMENT = new FranchiseDocument("f1", "Burger Town", "burger town");

    @Mock
    private FranchiseMongoRepository repository;

    private FranchiseRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new FranchiseRepositoryAdapter(repository, new ObjectMapperImp(), MongoResilienceFixture.mongoResilience());
    }

    @Test
    void shouldSaveAndMapBackToTheEntity() {
        when(repository.save(any(FranchiseDocument.class))).thenReturn(Mono.just(DOCUMENT));

        StepVerifier.create(adapter.save(ENTITY))
                .expectNext(ENTITY)
                .verifyComplete();
    }

    @Test
    void shouldSaveAll() {
        when(repository.saveAll(any(Flux.class))).thenReturn(Flux.just(DOCUMENT));

        StepVerifier.create(adapter.saveAll(Flux.just(ENTITY)))
                .expectNext(ENTITY)
                .verifyComplete();
    }

    @Test
    void shouldFindById() {
        when(repository.findById("f1")).thenReturn(Mono.just(DOCUMENT));

        StepVerifier.create(adapter.findById("f1"))
                .expectNext(ENTITY)
                .verifyComplete();
    }

    @Test
    void shouldFindByExample() {
        when(repository.findAll(any(Example.class))).thenReturn(Flux.just(DOCUMENT));

        StepVerifier.create(adapter.findByExample(ENTITY))
                .expectNext(ENTITY)
                .verifyComplete();
    }

    @Test
    void shouldFindAll() {
        when(repository.findAll()).thenReturn(Flux.just(DOCUMENT));

        StepVerifier.create(adapter.findAll())
                .expectNext(ENTITY)
                .verifyComplete();
    }

    @Test
    void shouldDeleteById() {
        when(repository.deleteById("f1")).thenReturn(Mono.empty());

        StepVerifier.create(adapter.deleteById("f1"))
                .verifyComplete();
    }
}
