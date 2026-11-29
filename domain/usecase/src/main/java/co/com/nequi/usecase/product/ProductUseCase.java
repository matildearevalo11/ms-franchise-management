package co.com.nequi.usecase.product;

import co.com.nequi.model.exception.BusinessException;
import co.com.nequi.model.franchise.gateways.FranchiseRepository;
import co.com.nequi.model.product.Product;
import co.com.nequi.model.product.gateways.ProductRepository;
import co.com.nequi.model.store.Store;
import co.com.nequi.model.store.StoreTopProduct;
import co.com.nequi.model.store.gateways.StoreRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static co.com.nequi.model.exception.BusinessErrorCode.FRANCHISE_NOT_FOUND;
import static co.com.nequi.model.exception.BusinessErrorCode.PRODUCT_ALREADY_EXISTS;
import static co.com.nequi.model.exception.BusinessErrorCode.PRODUCT_NOT_FOUND;
import static co.com.nequi.model.exception.BusinessErrorCode.STORE_NOT_FOUND;
import static co.com.nequi.usecase.rule.BusinessRules.forbid;
import static co.com.nequi.usecase.rule.BusinessRules.require;

@RequiredArgsConstructor
public class ProductUseCase {

    private static final int TOP_STOCK_CONCURRENCY = 8;

    private final ProductRepository productRepository;
    private final StoreRepository storeRepository;
    private final FranchiseRepository franchiseRepository;

    public Mono<Product> addProduct(String franchiseId, String storeId, String name, Integer stock) {
        return Mono.just(name)
                .map(String::trim)
                .flatMap(trimmedName -> requireStoreOfFranchise(franchiseId, storeId)
                        .then(forbid(() -> productRepository.existsByNameAndStoreId(trimmedName, storeId),
                                PRODUCT_ALREADY_EXISTS))
                        .then(Mono.fromSupplier(() -> Product.builder()
                                .name(trimmedName)
                                .stock(stock)
                                .storeId(storeId)
                                .build())))
                .flatMap(productRepository::create);
    }

    public Mono<Void> deleteProduct(String franchiseId, String storeId, String productId) {
        return requireStoreOfFranchise(franchiseId, storeId)
                .then(require(() -> productRepository.existsByIdAndStoreId(productId, storeId), PRODUCT_NOT_FOUND))
                .then(Mono.defer(() -> productRepository.deleteById(productId)));
    }

    public Mono<Product> updateProductStock(String franchiseId, String storeId, String productId, Integer stock) {
        return findProductOfStore(franchiseId, storeId, productId)
                .map(product -> product.toBuilder().stock(stock).build())
                .flatMap(productRepository::update);
    }

    public Mono<Product> updateProductName(String franchiseId, String storeId, String productId, String name) {
        return Mono.just(name)
                .map(String::trim)
                .flatMap(trimmedName -> findProductOfStore(franchiseId, storeId, productId)
                        .flatMap(product -> forbid(() -> productRepository.existsByNameAndStoreIdAndIdNot(
                                        trimmedName, storeId, productId), PRODUCT_ALREADY_EXISTS)
                                .thenReturn(product.toBuilder().name(trimmedName).build())))
                .flatMap(productRepository::update);
    }

    public Flux<StoreTopProduct> getTopStockProducts(String franchiseId) {
        return require(() -> franchiseRepository.existsById(franchiseId), FRANCHISE_NOT_FOUND)
                .thenMany(Flux.defer(() -> storeRepository.findByFranchiseIdSortedByName(franchiseId)))
                .flatMapSequential(this::topStockProductOf, TOP_STOCK_CONCURRENCY);
    }

    private Mono<StoreTopProduct> topStockProductOf(Store store) {
        return productRepository.findTopStockByStoreId(store.getId())
                .map(product -> StoreTopProduct.builder()
                        .storeId(store.getId())
                        .storeName(store.getName())
                        .product(product)
                        .build());
    }

    private Mono<Product> findProductOfStore(String franchiseId, String storeId, String productId) {
        return requireStoreOfFranchise(franchiseId, storeId)
                .then(Mono.defer(() -> productRepository.findByIdAndStoreId(productId, storeId)))
                .switchIfEmpty(Mono.error(() -> new BusinessException(PRODUCT_NOT_FOUND)));
    }

    private Mono<Void> requireStoreOfFranchise(String franchiseId, String storeId) {
        return require(() -> franchiseRepository.existsById(franchiseId), FRANCHISE_NOT_FOUND)
                .then(require(() -> storeRepository.existsByIdAndFranchiseId(storeId, franchiseId), STORE_NOT_FOUND));
    }
}
