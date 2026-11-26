package co.com.nequi.mongo.product;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

public interface ProductMongoRepository extends ReactiveMongoRepository<ProductDocument, String> {

    Mono<Boolean> existsByIdAndStoreId(String id, String storeId);

    Mono<Boolean> existsByNameKeyAndStoreId(String nameKey, String storeId);
}
