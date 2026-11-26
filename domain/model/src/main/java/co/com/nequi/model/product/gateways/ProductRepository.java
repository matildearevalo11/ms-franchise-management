package co.com.nequi.model.product.gateways;

import co.com.nequi.model.product.Product;
import reactor.core.publisher.Mono;

public interface ProductRepository {

    Mono<Product> create(Product product);

    Mono<Void> deleteById(String id);

    Mono<Boolean> existsByIdAndStoreId(String id, String storeId);

    Mono<Boolean> existsByNameAndStoreId(String name, String storeId);
}
