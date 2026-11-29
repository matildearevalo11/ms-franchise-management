package co.com.nequi.usecase.product;

import co.com.nequi.model.exception.BusinessErrorCode;
import co.com.nequi.model.exception.BusinessException;
import co.com.nequi.model.franchise.gateways.FranchiseRepository;
import co.com.nequi.model.product.Product;
import co.com.nequi.model.product.gateways.ProductRepository;
import co.com.nequi.model.store.Store;
import co.com.nequi.model.store.StoreTopProduct;
import co.com.nequi.model.store.gateways.StoreRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductUseCaseTest {

    private static final String FRANCHISE_ID = "6745f1c2e4b0a1b2c3d4e5f6";
    private static final String STORE_ID = "6745f1c2e4b0a1b2c3d4e5f7";
    private static final String PRODUCT_ID = "6745f1c2e4b0a1b2c3d4e5f8";
    private static final Product STORED_PRODUCT = Product.builder()
            .id(PRODUCT_ID).name("Double Burger").stock(50).storeId(STORE_ID).build();

    @Mock
    private ProductRepository productRepository;

    @Mock
    private StoreRepository storeRepository;

    @Mock
    private FranchiseRepository franchiseRepository;

    @InjectMocks
    private ProductUseCase productUseCase;

    @Test
    void shouldAddProductLeavingTheIdToTheRepository() {
        givenStoreOfTheFranchise();
        when(productRepository.existsByNameAndStoreId("Double Burger", STORE_ID)).thenReturn(Mono.just(false));
        when(productRepository.create(any(Product.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(productUseCase.addProduct(FRANCHISE_ID, STORE_ID, "Double Burger", 50))
                .assertNext(product -> {
                    assertThat(product.getId()).isNull();
                    assertThat(product.getName()).isEqualTo("Double Burger");
                    assertThat(product.getStock()).isEqualTo(50);
                    assertThat(product.getStoreId()).isEqualTo(STORE_ID);
                })
                .verifyComplete();
    }

    @Test
    void shouldAddProductWithZeroStock() {
        givenStoreOfTheFranchise();
        when(productRepository.existsByNameAndStoreId("Fries", STORE_ID)).thenReturn(Mono.just(false));
        when(productRepository.create(any(Product.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(productUseCase.addProduct(FRANCHISE_ID, STORE_ID, "Fries", 0))
                .assertNext(product -> assertThat(product.getStock()).isZero())
                .verifyComplete();
    }

    @Test
    void shouldTrimNameBeforeCheckingAndCreating() {
        givenStoreOfTheFranchise();
        when(productRepository.existsByNameAndStoreId("Double Burger", STORE_ID)).thenReturn(Mono.just(false));
        when(productRepository.create(any(Product.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(productUseCase.addProduct(FRANCHISE_ID, STORE_ID, "  Double Burger  ", 50))
                .expectNextCount(1)
                .verifyComplete();

        ArgumentCaptor<Product> created = ArgumentCaptor.forClass(Product.class);
        verify(productRepository).create(created.capture());
        assertThat(created.getValue().getName()).isEqualTo("Double Burger");
    }

    @Test
    void shouldNotAddProductWhenFranchiseDoesNotExist() {
        when(franchiseRepository.existsById(FRANCHISE_ID)).thenReturn(Mono.just(false));

        StepVerifier.create(productUseCase.addProduct(FRANCHISE_ID, STORE_ID, "Double Burger", 50))
                .expectErrorMatches(error -> isBusinessError(error, BusinessErrorCode.FRANCHISE_NOT_FOUND))
                .verify();

        verifyNoInteractions(storeRepository, productRepository);
    }

    @Test
    void shouldNotAddProductWhenStoreDoesNotBelongToTheFranchise() {
        when(franchiseRepository.existsById(FRANCHISE_ID)).thenReturn(Mono.just(true));
        when(storeRepository.existsByIdAndFranchiseId(STORE_ID, FRANCHISE_ID)).thenReturn(Mono.just(false));

        StepVerifier.create(productUseCase.addProduct(FRANCHISE_ID, STORE_ID, "Double Burger", 50))
                .expectErrorMatches(error -> isBusinessError(error, BusinessErrorCode.STORE_NOT_FOUND))
                .verify();

        verifyNoInteractions(productRepository);
    }

    @Test
    void shouldNotAddProductWithDuplicatedNameInTheSameStore() {
        givenStoreOfTheFranchise();
        when(productRepository.existsByNameAndStoreId("Double Burger", STORE_ID)).thenReturn(Mono.just(true));

        StepVerifier.create(productUseCase.addProduct(FRANCHISE_ID, STORE_ID, "Double Burger", 50))
                .expectErrorMatches(error -> isBusinessError(error, BusinessErrorCode.PRODUCT_ALREADY_EXISTS))
                .verify();

        verify(productRepository, never()).create(any());
    }

    @Test
    void shouldPropagateDuplicateDetectedWhileCreating() {
        givenStoreOfTheFranchise();
        when(productRepository.existsByNameAndStoreId("Double Burger", STORE_ID)).thenReturn(Mono.just(false));
        when(productRepository.create(any(Product.class)))
                .thenReturn(Mono.error(new BusinessException(BusinessErrorCode.PRODUCT_ALREADY_EXISTS)));

        StepVerifier.create(productUseCase.addProduct(FRANCHISE_ID, STORE_ID, "Double Burger", 50))
                .expectErrorMatches(error -> isBusinessError(error, BusinessErrorCode.PRODUCT_ALREADY_EXISTS))
                .verify();
    }

    @Test
    void shouldDeleteProductOfTheStore() {
        givenStoreOfTheFranchise();
        when(productRepository.existsByIdAndStoreId(PRODUCT_ID, STORE_ID)).thenReturn(Mono.just(true));
        when(productRepository.deleteById(PRODUCT_ID)).thenReturn(Mono.empty());

        StepVerifier.create(productUseCase.deleteProduct(FRANCHISE_ID, STORE_ID, PRODUCT_ID))
                .verifyComplete();

        verify(productRepository).deleteById(PRODUCT_ID);
    }

    @Test
    void shouldNotDeleteProductWhenFranchiseDoesNotExist() {
        when(franchiseRepository.existsById(FRANCHISE_ID)).thenReturn(Mono.just(false));

        StepVerifier.create(productUseCase.deleteProduct(FRANCHISE_ID, STORE_ID, PRODUCT_ID))
                .expectErrorMatches(error -> isBusinessError(error, BusinessErrorCode.FRANCHISE_NOT_FOUND))
                .verify();

        verifyNoInteractions(storeRepository, productRepository);
    }

    @Test
    void shouldNotDeleteProductWhenStoreDoesNotBelongToTheFranchise() {
        when(franchiseRepository.existsById(FRANCHISE_ID)).thenReturn(Mono.just(true));
        when(storeRepository.existsByIdAndFranchiseId(STORE_ID, FRANCHISE_ID)).thenReturn(Mono.just(false));

        StepVerifier.create(productUseCase.deleteProduct(FRANCHISE_ID, STORE_ID, PRODUCT_ID))
                .expectErrorMatches(error -> isBusinessError(error, BusinessErrorCode.STORE_NOT_FOUND))
                .verify();

        verifyNoInteractions(productRepository);
    }

    @Test
    void shouldNotDeleteProductThatIsNotInTheStore() {
        givenStoreOfTheFranchise();
        when(productRepository.existsByIdAndStoreId(PRODUCT_ID, STORE_ID)).thenReturn(Mono.just(false));

        StepVerifier.create(productUseCase.deleteProduct(FRANCHISE_ID, STORE_ID, PRODUCT_ID))
                .expectErrorMatches(error -> isBusinessError(error, BusinessErrorCode.PRODUCT_NOT_FOUND))
                .verify();

        verify(productRepository, never()).deleteById(any());
    }

    @Test
    void shouldReplaceTheStockOfTheProduct() {
        givenStoreOfTheFranchise();
        when(productRepository.findByIdAndStoreId(PRODUCT_ID, STORE_ID)).thenReturn(Mono.just(STORED_PRODUCT));
        when(productRepository.update(any(Product.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(productUseCase.updateProductStock(FRANCHISE_ID, STORE_ID, PRODUCT_ID, 120))
                .expectNext(STORED_PRODUCT.toBuilder().stock(120).build())
                .verifyComplete();
    }

    @Test
    void shouldAllowSettingTheStockToZero() {
        givenStoreOfTheFranchise();
        when(productRepository.findByIdAndStoreId(PRODUCT_ID, STORE_ID)).thenReturn(Mono.just(STORED_PRODUCT));
        when(productRepository.update(any(Product.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(productUseCase.updateProductStock(FRANCHISE_ID, STORE_ID, PRODUCT_ID, 0))
                .assertNext(product -> assertThat(product.getStock()).isZero())
                .verifyComplete();
    }

    @Test
    void shouldNotUpdateStockWhenFranchiseDoesNotExist() {
        when(franchiseRepository.existsById(FRANCHISE_ID)).thenReturn(Mono.just(false));

        StepVerifier.create(productUseCase.updateProductStock(FRANCHISE_ID, STORE_ID, PRODUCT_ID, 120))
                .expectErrorMatches(error -> isBusinessError(error, BusinessErrorCode.FRANCHISE_NOT_FOUND))
                .verify();

        verifyNoInteractions(storeRepository, productRepository);
    }

    @Test
    void shouldNotUpdateStockWhenStoreDoesNotBelongToTheFranchise() {
        when(franchiseRepository.existsById(FRANCHISE_ID)).thenReturn(Mono.just(true));
        when(storeRepository.existsByIdAndFranchiseId(STORE_ID, FRANCHISE_ID)).thenReturn(Mono.just(false));

        StepVerifier.create(productUseCase.updateProductStock(FRANCHISE_ID, STORE_ID, PRODUCT_ID, 120))
                .expectErrorMatches(error -> isBusinessError(error, BusinessErrorCode.STORE_NOT_FOUND))
                .verify();

        verifyNoInteractions(productRepository);
    }

    @Test
    void shouldNotUpdateStockOfAProductThatIsNotInTheStore() {
        givenStoreOfTheFranchise();
        when(productRepository.findByIdAndStoreId(PRODUCT_ID, STORE_ID)).thenReturn(Mono.empty());

        StepVerifier.create(productUseCase.updateProductStock(FRANCHISE_ID, STORE_ID, PRODUCT_ID, 120))
                .expectErrorMatches(error -> isBusinessError(error, BusinessErrorCode.PRODUCT_NOT_FOUND))
                .verify();

        verify(productRepository, never()).update(any());
    }

    @Test
    void shouldRenameProductKeepingItsStock() {
        givenStoreOfTheFranchise();
        when(productRepository.findByIdAndStoreId(PRODUCT_ID, STORE_ID)).thenReturn(Mono.just(STORED_PRODUCT));
        when(productRepository.existsByNameAndStoreIdAndIdNot("Double Cheeseburger", STORE_ID, PRODUCT_ID))
                .thenReturn(Mono.just(false));
        when(productRepository.update(any(Product.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(productUseCase.updateProductName(FRANCHISE_ID, STORE_ID, PRODUCT_ID, "  Double Cheeseburger  "))
                .expectNext(STORED_PRODUCT.toBuilder().name("Double Cheeseburger").build())
                .verifyComplete();
    }

    @Test
    void shouldNotRenameProductWhenFranchiseDoesNotExist() {
        when(franchiseRepository.existsById(FRANCHISE_ID)).thenReturn(Mono.just(false));

        StepVerifier.create(productUseCase.updateProductName(FRANCHISE_ID, STORE_ID, PRODUCT_ID, "Double Cheeseburger"))
                .expectErrorMatches(error -> isBusinessError(error, BusinessErrorCode.FRANCHISE_NOT_FOUND))
                .verify();

        verifyNoInteractions(storeRepository, productRepository);
    }

    @Test
    void shouldNotRenameProductWhenStoreDoesNotBelongToTheFranchise() {
        when(franchiseRepository.existsById(FRANCHISE_ID)).thenReturn(Mono.just(true));
        when(storeRepository.existsByIdAndFranchiseId(STORE_ID, FRANCHISE_ID)).thenReturn(Mono.just(false));

        StepVerifier.create(productUseCase.updateProductName(FRANCHISE_ID, STORE_ID, PRODUCT_ID, "Double Cheeseburger"))
                .expectErrorMatches(error -> isBusinessError(error, BusinessErrorCode.STORE_NOT_FOUND))
                .verify();

        verifyNoInteractions(productRepository);
    }

    @Test
    void shouldNotRenameProductThatIsNotInTheStore() {
        givenStoreOfTheFranchise();
        when(productRepository.findByIdAndStoreId(PRODUCT_ID, STORE_ID)).thenReturn(Mono.empty());

        StepVerifier.create(productUseCase.updateProductName(FRANCHISE_ID, STORE_ID, PRODUCT_ID, "Double Cheeseburger"))
                .expectErrorMatches(error -> isBusinessError(error, BusinessErrorCode.PRODUCT_NOT_FOUND))
                .verify();

        verify(productRepository, never()).existsByNameAndStoreIdAndIdNot(any(), any(), any());
        verify(productRepository, never()).update(any());
    }

    @Test
    void shouldNotRenameProductToTheNameOfAnotherProductOfTheStore() {
        givenStoreOfTheFranchise();
        when(productRepository.findByIdAndStoreId(PRODUCT_ID, STORE_ID)).thenReturn(Mono.just(STORED_PRODUCT));
        when(productRepository.existsByNameAndStoreIdAndIdNot("Fries", STORE_ID, PRODUCT_ID)).thenReturn(Mono.just(true));

        StepVerifier.create(productUseCase.updateProductName(FRANCHISE_ID, STORE_ID, PRODUCT_ID, "Fries"))
                .expectErrorMatches(error -> isBusinessError(error, BusinessErrorCode.PRODUCT_ALREADY_EXISTS))
                .verify();

        verify(productRepository, never()).update(any());
    }

    @Test
    void shouldReturnTheTopStockProductOfEachStoreInTheOrderTheStoresCome() {
        Store downtown = Store.builder().id("s1").name("Downtown").franchiseId(FRANCHISE_ID).build();
        Store uptown = Store.builder().id("s2").name("Uptown").franchiseId(FRANCHISE_ID).build();
        Product burger = Product.builder().id("p1").name("Double Burger").stock(120).storeId("s1").build();
        Product fries = Product.builder().id("p2").name("Large Fries").stock(80).storeId("s2").build();
        when(franchiseRepository.existsById(FRANCHISE_ID)).thenReturn(Mono.just(true));
        when(storeRepository.findByFranchiseIdSortedByName(FRANCHISE_ID)).thenReturn(Flux.just(downtown, uptown));
        when(productRepository.findTopStockByStoreId("s1")).thenReturn(Mono.just(burger).delayElement(Duration.ofMillis(50)));
        when(productRepository.findTopStockByStoreId("s2")).thenReturn(Mono.just(fries));

        StepVerifier.create(productUseCase.getTopStockProducts(FRANCHISE_ID))
                .expectNext(StoreTopProduct.builder().storeId("s1").storeName("Downtown").product(burger).build())
                .expectNext(StoreTopProduct.builder().storeId("s2").storeName("Uptown").product(fries).build())
                .verifyComplete();
    }

    @Test
    void shouldLeaveOutStoresWithoutProducts() {
        Store empty = Store.builder().id("s1").name("Empty").franchiseId(FRANCHISE_ID).build();
        when(franchiseRepository.existsById(FRANCHISE_ID)).thenReturn(Mono.just(true));
        when(storeRepository.findByFranchiseIdSortedByName(FRANCHISE_ID)).thenReturn(Flux.just(empty));
        when(productRepository.findTopStockByStoreId("s1")).thenReturn(Mono.empty());

        StepVerifier.create(productUseCase.getTopStockProducts(FRANCHISE_ID))
                .verifyComplete();
    }

    @Test
    void shouldReturnNothingWhenTheFranchiseHasNoStores() {
        when(franchiseRepository.existsById(FRANCHISE_ID)).thenReturn(Mono.just(true));
        when(storeRepository.findByFranchiseIdSortedByName(FRANCHISE_ID)).thenReturn(Flux.empty());

        StepVerifier.create(productUseCase.getTopStockProducts(FRANCHISE_ID))
                .verifyComplete();

        verifyNoInteractions(productRepository);
    }

    @Test
    void shouldNotLookForStoresWhenFranchiseDoesNotExist() {
        when(franchiseRepository.existsById(FRANCHISE_ID)).thenReturn(Mono.just(false));

        StepVerifier.create(productUseCase.getTopStockProducts(FRANCHISE_ID))
                .expectErrorMatches(error -> isBusinessError(error, BusinessErrorCode.FRANCHISE_NOT_FOUND))
                .verify();

        verifyNoInteractions(storeRepository, productRepository);
    }

    private void givenStoreOfTheFranchise() {
        when(franchiseRepository.existsById(FRANCHISE_ID)).thenReturn(Mono.just(true));
        when(storeRepository.existsByIdAndFranchiseId(STORE_ID, FRANCHISE_ID)).thenReturn(Mono.just(true));
    }

    private static boolean isBusinessError(Throwable error, BusinessErrorCode code) {
        return error instanceof BusinessException business && business.getErrorCode() == code;
    }
}
