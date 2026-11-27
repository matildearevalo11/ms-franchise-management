package co.com.nequi.mongo.product;

import co.com.nequi.model.exception.BusinessErrorCode;
import co.com.nequi.model.exception.BusinessException;
import co.com.nequi.model.product.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.reactivecommons.utils.ObjectMapperImp;
import org.springframework.dao.DuplicateKeyException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductRepositoryAdapterTest {

    private static final Product PRODUCT = Product.builder()
            .id("p1").name("Double Burger").stock(50).storeId("s1").build();
    private static final ProductDocument DOCUMENT = new ProductDocument("p1", "Double Burger", "double burger", 50, "s1");

    @Mock
    private ProductMongoRepository repository;

    private ProductRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new ProductRepositoryAdapter(repository, new ObjectMapperImp());
    }

    @Test
    void shouldInsertProductWithNormalizedNameKey() {
        when(repository.insert(any(ProductDocument.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(adapter.create(PRODUCT))
                .expectNext(PRODUCT)
                .verifyComplete();

        verify(repository).insert(DOCUMENT);
    }

    @Test
    void shouldTranslateDuplicateKeyIntoBusinessError() {
        when(repository.insert(any(ProductDocument.class))).thenReturn(Mono.error(new DuplicateKeyException("E11000")));

        StepVerifier.create(adapter.create(PRODUCT))
                .expectErrorMatches(error -> error instanceof BusinessException business
                        && business.getErrorCode() == BusinessErrorCode.PRODUCT_ALREADY_EXISTS)
                .verify();
    }

    @Test
    void shouldUpdateProductKeepingTheNormalizedNameKey() {
        when(repository.save(any(ProductDocument.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(adapter.update(PRODUCT))
                .expectNext(PRODUCT)
                .verifyComplete();

        verify(repository).save(DOCUMENT);
    }

    @Test
    void shouldFindProductOfTheStore() {
        when(repository.findByIdAndStoreId("p1", "s1")).thenReturn(Mono.just(DOCUMENT));

        StepVerifier.create(adapter.findByIdAndStoreId("p1", "s1"))
                .expectNext(PRODUCT)
                .verifyComplete();
    }

    @Test
    void shouldCompleteEmptyWhenTheProductIsNotInTheStore() {
        when(repository.findByIdAndStoreId("p1", "s2")).thenReturn(Mono.empty());

        StepVerifier.create(adapter.findByIdAndStoreId("p1", "s2"))
                .verifyComplete();
    }

    @Test
    void shouldFindTheTopStockProductOfTheStore() {
        when(repository.findFirstByStoreIdOrderByStockDescNameKeyAsc("s1")).thenReturn(Mono.just(DOCUMENT));

        StepVerifier.create(adapter.findTopStockByStoreId("s1"))
                .expectNext(PRODUCT)
                .verifyComplete();
    }

    @Test
    void shouldCheckWhetherTheProductBelongsToTheStore() {
        when(repository.existsByIdAndStoreId("p1", "s1")).thenReturn(Mono.just(true));

        StepVerifier.create(adapter.existsByIdAndStoreId("p1", "s1"))
                .expectNext(true)
                .verifyComplete();
    }

    @Test
    void shouldDeleteProductById() {
        when(repository.deleteById("p1")).thenReturn(Mono.empty());

        StepVerifier.create(adapter.deleteById("p1"))
                .verifyComplete();

        verify(repository).deleteById("p1");
    }

    @Test
    void shouldCheckNameInsideTheStoreIgnoringCase() {
        when(repository.existsByNameKeyAndStoreId("double burger", "s1")).thenReturn(Mono.just(true));

        StepVerifier.create(adapter.existsByNameAndStoreId("DOUBLE Burger", "s1"))
                .expectNext(true)
                .verifyComplete();
    }
}
