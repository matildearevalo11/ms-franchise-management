package co.com.nequi.model.product.gateways;

import co.com.nequi.model.product.Product;
import reactor.core.publisher.Mono;

public interface ProductRepository {

    Mono<Product> create(Product product);

    Mono<Product> update(Product product);

    Mono<Void> deleteById(String id);

    Mono<Product> findByIdAndStoreId(String id, String storeId);

    Mono<Product> findTopStockByStoreId(String storeId);

    Mono<Boolean> existsByIdAndStoreId(String id, String storeId);

    Mono<Boolean> existsByNameAndStoreId(String name, String storeId);

    Mono<Boolean> existsByNameAndStoreIdAndIdNot(String name, String storeId, String id);
}
