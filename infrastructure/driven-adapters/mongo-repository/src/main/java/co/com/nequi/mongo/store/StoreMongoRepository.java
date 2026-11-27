package co.com.nequi.mongo.store;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface StoreMongoRepository extends ReactiveMongoRepository<StoreDocument, String> {

    Flux<StoreDocument> findByFranchiseIdOrderByNameKeyAsc(String franchiseId);

    Mono<Boolean> existsByIdAndFranchiseId(String id, String franchiseId);

    Mono<Boolean> existsByNameKeyAndFranchiseId(String nameKey, String franchiseId);

    Mono<Boolean> existsByNameKeyAndFranchiseIdAndIdNot(String nameKey, String franchiseId, String id);
}
