package co.com.nequi.model.store.gateways;

import co.com.nequi.model.store.Store;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface StoreRepository {

    Mono<Store> create(Store store);

    Mono<Store> update(Store store);

    Flux<Store> findByFranchiseIdSortedByName(String franchiseId);

    Mono<Boolean> existsByIdAndFranchiseId(String id, String franchiseId);

    Mono<Boolean> existsByNameAndFranchiseId(String name, String franchiseId);

    Mono<Boolean> existsByNameAndFranchiseIdAndIdNot(String name, String franchiseId, String id);
}
