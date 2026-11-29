package co.com.nequi.mongo.franchise;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

public interface FranchiseMongoRepository extends ReactiveMongoRepository<FranchiseDocument, String> {

    Mono<Boolean> existsByNameKey(String nameKey);

    Mono<Boolean> existsByNameKeyAndIdNot(String nameKey, String id);
}
