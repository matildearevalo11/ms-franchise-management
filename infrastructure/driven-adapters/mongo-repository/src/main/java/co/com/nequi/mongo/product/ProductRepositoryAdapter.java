package co.com.nequi.mongo.product;

import co.com.nequi.model.product.Product;
import co.com.nequi.model.product.gateways.ProductRepository;
import co.com.nequi.mongo.common.DuplicateKeyTranslator;
import co.com.nequi.mongo.common.NameKey;
import co.com.nequi.mongo.helper.AdapterOperations;
import co.com.nequi.mongo.resilience.MongoResilience;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import static co.com.nequi.model.exception.BusinessErrorCode.PRODUCT_ALREADY_EXISTS;

@Repository
public class ProductRepositoryAdapter
        extends AdapterOperations<Product, ProductDocument, String, ProductMongoRepository>
        implements ProductRepository {

    private final MongoResilience resilience;

    public ProductRepositoryAdapter(ProductMongoRepository repository, ObjectMapper mapper, MongoResilience resilience) {
        super(repository, mapper, document -> mapper.mapBuilder(document, Product.ProductBuilder.class).build());
        this.resilience = resilience;
    }

    @Override
    public Mono<Product> create(Product product) {
        return resilience.withoutRetry(repository.insert(toDocument(product))
                .transform(DuplicateKeyTranslator.toBusinessError(PRODUCT_ALREADY_EXISTS)))
                .map(this::toEntity);
    }

    @Override
    public Mono<Product> update(Product product) {
        return resilience.withRetry(repository.save(toDocument(product))
                .transform(DuplicateKeyTranslator.toBusinessError(PRODUCT_ALREADY_EXISTS)))
                .map(this::toEntity);
    }

    @Override
    public Mono<Void> deleteById(String id) {
        return resilience.withRetry(super.deleteById(id));
    }

    @Override
    public Mono<Product> findByIdAndStoreId(String id, String storeId) {
        return doQuery(resilience.withRetry(repository.findByIdAndStoreId(id, storeId)));
    }

    @Override
    public Mono<Product> findTopStockByStoreId(String storeId) {
        return doQuery(resilience.withRetry(repository.findFirstByStoreIdOrderByStockDescNameKeyAsc(storeId)));
    }

    @Override
    public Mono<Boolean> existsByIdAndStoreId(String id, String storeId) {
        return resilience.withRetry(repository.existsByIdAndStoreId(id, storeId));
    }

    @Override
    public Mono<Boolean> existsByNameAndStoreId(String name, String storeId) {
        return resilience.withRetry(repository.existsByNameKeyAndStoreId(NameKey.of(name), storeId));
    }

    @Override
    public Mono<Boolean> existsByNameAndStoreIdAndIdNot(String name, String storeId, String id) {
        return resilience.withRetry(repository.existsByNameKeyAndStoreIdAndIdNot(NameKey.of(name), storeId, id));
    }

    private ProductDocument toDocument(Product product) {
        ProductDocument document = toData(product);
        document.setNameKey(NameKey.of(product.getName()));
        return document;
    }
}
