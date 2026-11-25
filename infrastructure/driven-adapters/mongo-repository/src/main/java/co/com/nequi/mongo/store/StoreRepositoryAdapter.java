package co.com.nequi.mongo.store;

import co.com.nequi.model.exception.BusinessErrorCode;
import co.com.nequi.model.exception.BusinessException;
import co.com.nequi.model.store.gateways.StoreRepository;
import co.com.nequi.model.store.Store;
import co.com.nequi.mongo.common.NameKey;
import co.com.nequi.mongo.helper.AdapterOperations;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public class StoreRepositoryAdapter
        extends AdapterOperations<Store, StoreDocument, String, StoreMongoRepository>
        implements StoreRepository {

    public StoreRepositoryAdapter(StoreMongoRepository repository, ObjectMapper mapper) {
        super(repository, mapper, document -> mapper.mapBuilder(document, Store.StoreBuilder.class).build());
    }

    @Override
    public Mono<Store> create(Store store) {
        return repository.insert(toDocument(store))
                .onErrorMap(DuplicateKeyException.class,
                        duplicate -> new BusinessException(BusinessErrorCode.STORE_ALREADY_EXISTS))
                .map(this::toEntity);
    }

    @Override
    public Mono<Boolean> existsByNameAndFranchiseId(String name, String franchiseId) {
        return repository.existsByNameKeyAndFranchiseId(NameKey.of(name), franchiseId);
    }

    private StoreDocument toDocument(Store store) {
        StoreDocument document = toData(store);
        document.setNameKey(NameKey.of(store.getName()));
        return document;
    }
}
