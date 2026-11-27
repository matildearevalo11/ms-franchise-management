package co.com.nequi.mongo.product;

import co.com.nequi.model.product.Product;
import co.com.nequi.model.product.gateways.ProductRepository;
import co.com.nequi.mongo.common.DuplicateKeyTranslator;
import co.com.nequi.mongo.common.NameKey;
import co.com.nequi.mongo.helper.AdapterOperations;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import static co.com.nequi.model.exception.BusinessErrorCode.PRODUCT_ALREADY_EXISTS;

@Repository
public class ProductRepositoryAdapter
        extends AdapterOperations<Product, ProductDocument, String, ProductMongoRepository>
        implements ProductRepository {

    public ProductRepositoryAdapter(ProductMongoRepository repository, ObjectMapper mapper) {
        super(repository, mapper, document -> mapper.mapBuilder(document, Product.ProductBuilder.class).build());
    }

    @Override
    public Mono<Product> create(Product product) {
        return repository.insert(toDocument(product))
                .transform(DuplicateKeyTranslator.toBusinessError(PRODUCT_ALREADY_EXISTS))
                .map(this::toEntity);
    }

    @Override
    public Mono<Product> update(Product product) {
        return repository.save(toDocument(product))
                .map(this::toEntity);
    }

    @Override
    public Mono<Product> findByIdAndStoreId(String id, String storeId) {
        return doQuery(repository.findByIdAndStoreId(id, storeId));
    }

    @Override
    public Mono<Product> findTopStockByStoreId(String storeId) {
        return doQuery(repository.findFirstByStoreIdOrderByStockDescNameKeyAsc(storeId));
    }

    @Override
    public Mono<Boolean> existsByIdAndStoreId(String id, String storeId) {
        return repository.existsByIdAndStoreId(id, storeId);
    }

    @Override
    public Mono<Boolean> existsByNameAndStoreId(String name, String storeId) {
        return repository.existsByNameKeyAndStoreId(NameKey.of(name), storeId);
    }

    private ProductDocument toDocument(Product product) {
        ProductDocument document = toData(product);
        document.setNameKey(NameKey.of(product.getName()));
        return document;
    }
}
