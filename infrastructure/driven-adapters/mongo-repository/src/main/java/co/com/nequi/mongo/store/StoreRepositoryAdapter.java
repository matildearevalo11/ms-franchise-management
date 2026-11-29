package co.com.nequi.mongo.store;

import co.com.nequi.model.store.Store;
import co.com.nequi.model.store.gateways.StoreRepository;
import co.com.nequi.mongo.common.DuplicateKeyTranslator;
import co.com.nequi.mongo.common.NameKey;
import co.com.nequi.mongo.helper.AdapterOperations;
import co.com.nequi.mongo.resilience.MongoResilience;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static co.com.nequi.model.exception.BusinessErrorCode.STORE_ALREADY_EXISTS;

@Repository
public class StoreRepositoryAdapter
        extends AdapterOperations<Store, StoreDocument, String, StoreMongoRepository>
        implements StoreRepository {

    private final MongoResilience resilience;

    public StoreRepositoryAdapter(StoreMongoRepository repository, ObjectMapper mapper, MongoResilience resilience) {
        super(repository, mapper, document -> mapper.mapBuilder(document, Store.StoreBuilder.class).build());
        this.resilience = resilience;
    }

    @Override
    public Mono<Store> create(Store store) {
        return resilience.withoutRetry(repository.insert(toDocument(store))
                .transform(DuplicateKeyTranslator.toBusinessError(STORE_ALREADY_EXISTS)))
                .map(this::toEntity);
    }

    @Override
    public Mono<Store> update(Store store) {
        return resilience.withRetry(repository.save(toDocument(store))
                .transform(DuplicateKeyTranslator.toBusinessError(STORE_ALREADY_EXISTS)))
                .map(this::toEntity);
    }

    @Override
    public Flux<Store> findByFranchiseIdSortedByName(String franchiseId) {
        return doQueryMany(resilience.withoutRetry(repository.findByFranchiseIdOrderByNameKeyAsc(franchiseId)));
    }

    @Override
    public Mono<Boolean> existsByIdAndFranchiseId(String id, String franchiseId) {
        return resilience.withRetry(repository.existsByIdAndFranchiseId(id, franchiseId));
    }

    @Override
    public Mono<Boolean> existsByNameAndFranchiseId(String name, String franchiseId) {
        return resilience.withRetry(repository.existsByNameKeyAndFranchiseId(NameKey.of(name), franchiseId));
    }

    @Override
    public Mono<Boolean> existsByNameAndFranchiseIdAndIdNot(String name, String franchiseId, String id) {
        return resilience.withRetry(repository.existsByNameKeyAndFranchiseIdAndIdNot(NameKey.of(name), franchiseId, id));
    }

    private StoreDocument toDocument(Store store) {
        StoreDocument document = toData(store);
        document.setNameKey(NameKey.of(store.getName()));
        return document;
    }
}
