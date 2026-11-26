package co.com.nequi.model.store.gateways;

import co.com.nequi.model.store.Store;
import reactor.core.publisher.Mono;

public interface StoreRepository {

    Mono<Store> create(Store store);

    Mono<Boolean> existsByIdAndFranchiseId(String id, String franchiseId);

    Mono<Boolean> existsByNameAndFranchiseId(String name, String franchiseId);
}
