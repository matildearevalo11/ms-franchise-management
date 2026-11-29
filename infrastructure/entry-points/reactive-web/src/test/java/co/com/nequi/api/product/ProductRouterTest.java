package co.com.nequi.api.product;

import co.com.nequi.api.RouterTestSupport;
import co.com.nequi.model.exception.BusinessErrorCode;
import co.com.nequi.model.exception.BusinessException;
import co.com.nequi.model.product.Product;
import co.com.nequi.model.store.StoreTopProduct;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ProductRouterTest extends RouterTestSupport {

    private static final String PRODUCTS_URI = "/api/v1/franchises/{franchiseId}/stores/{storeId}/products";
    private static final Product PRODUCT = Product.builder()
            .id(PRODUCT_ID).name("Double Burger").stock(50).storeId(STORE_ID).build();

    @Test
    void shouldAddProduct() {
        when(productUseCase.addProduct(FRANCHISE_ID, STORE_ID, "Double Burger", 50)).thenReturn(Mono.just(PRODUCT));

        post(FRANCHISE_ID, STORE_ID, Map.of("name", "Double Burger", "stock", 50))
                .expectStatus().isCreated()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectHeader().value("Location", location -> location.endsWith(
                        "/api/v1/franchises/" + FRANCHISE_ID + "/stores/" + STORE_ID + "/products/" + PRODUCT_ID))
                .expectBody()
                .jsonPath("$.id").isEqualTo(PRODUCT_ID)
                .jsonPath("$.name").isEqualTo("Double Burger")
                .jsonPath("$.stock").isEqualTo(50)
                .jsonPath("$.storeId").isEqualTo(STORE_ID);
    }

    @Test
    void shouldAcceptZeroStock() {
        when(productUseCase.addProduct(FRANCHISE_ID, STORE_ID, "Fries", 0))
                .thenReturn(Mono.just(Product.builder().id(PRODUCT_ID).name("Fries").stock(0).storeId(STORE_ID).build()));

        post(FRANCHISE_ID, STORE_ID, Map.of("name", "Fries", "stock", 0))
                .expectStatus().isCreated()
                .expectBody().jsonPath("$.stock").isEqualTo(0);
    }

    @Test
    void shouldRejectInvalidFranchiseId() {
        post("not-an-object-id", STORE_ID, Map.of("name", "Fries", "stock", 1))
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors[0].field").isEqualTo("franchiseId")
                .jsonPath("$.errors[0].message").isEqualTo("Franchise id must be a valid ObjectId");

        verifyNoInteractions(productUseCase);
    }

    @Test
    void shouldRejectInvalidStoreId() {
        post(FRANCHISE_ID, "123", Map.of("name", "Fries", "stock", 1))
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors[0].field").isEqualTo("storeId")
                .jsonPath("$.errors[0].message").isEqualTo("Store id must be a valid ObjectId");

        verifyNoInteractions(productUseCase);
    }

    @Test
    void shouldReportEveryInvalidFieldSortedByName() {
        post(FRANCHISE_ID, STORE_ID, Map.of("name", " ", "stock", -1))
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.code").isEqualTo("INVALID_REQUEST")
                .jsonPath("$.errors.length()").isEqualTo(2)
                .jsonPath("$.errors[0].field").isEqualTo("name")
                .jsonPath("$.errors[0].message").isEqualTo("Product name is required")
                .jsonPath("$.errors[1].field").isEqualTo("stock")
                .jsonPath("$.errors[1].message").isEqualTo("Product stock must be greater than or equal to 0");

        verifyNoInteractions(productUseCase);
    }

    @Test
    void shouldRejectMissingStock() {
        post(FRANCHISE_ID, STORE_ID, Map.of("name", "Fries"))
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors[0].field").isEqualTo("stock")
                .jsonPath("$.errors[0].message").isEqualTo("Product stock is required");

        verifyNoInteractions(productUseCase);
    }

    @Test
    void shouldRejectNameLongerThanMaxLength() {
        post(FRANCHISE_ID, STORE_ID, Map.of("name", "a".repeat(101), "stock", 1))
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors[0].message").isEqualTo("Product name must have at most 100 characters");

        verifyNoInteractions(productUseCase);
    }

    @Test
    void shouldRejectDecimalStock() {
        postRaw("{\"name\": \"Fries\", \"stock\": 10.5}")
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.code").isEqualTo("INVALID_REQUEST")
                .jsonPath("$.errors[0].field").isEqualTo("body");

        verifyNoInteractions(productUseCase);
    }

    @Test
    void shouldRejectTextStock() {
        postRaw("{\"name\": \"Fries\", \"stock\": \"ten\"}")
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors[0].field").isEqualTo("body");

        verifyNoInteractions(productUseCase);
    }

    @Test
    void shouldReturnNotFoundWhenFranchiseDoesNotExist() {
        when(productUseCase.addProduct(FRANCHISE_ID, STORE_ID, "Fries", 1))
                .thenReturn(Mono.error(new BusinessException(BusinessErrorCode.FRANCHISE_NOT_FOUND)));

        post(FRANCHISE_ID, STORE_ID, Map.of("name", "Fries", "stock", 1))
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.code").isEqualTo("FRANCHISE_NOT_FOUND");
    }

    @Test
    void shouldReturnNotFoundWhenStoreDoesNotBelongToTheFranchise() {
        when(productUseCase.addProduct(FRANCHISE_ID, STORE_ID, "Fries", 1))
                .thenReturn(Mono.error(new BusinessException(BusinessErrorCode.STORE_NOT_FOUND)));

        post(FRANCHISE_ID, STORE_ID, Map.of("name", "Fries", "stock", 1))
                .expectStatus().isNotFound()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.title").isEqualTo("Not Found")
                .jsonPath("$.detail").isEqualTo("Store was not found in the franchise")
                .jsonPath("$.code").isEqualTo("STORE_NOT_FOUND")
                .jsonPath("$.timestamp").isEqualTo(FIXED_TIMESTAMP);
    }

    @Test
    void shouldReturnConflictWhenProductNameIsTaken() {
        when(productUseCase.addProduct(FRANCHISE_ID, STORE_ID, "Fries", 1))
                .thenReturn(Mono.error(new BusinessException(BusinessErrorCode.PRODUCT_ALREADY_EXISTS)));

        post(FRANCHISE_ID, STORE_ID, Map.of("name", "Fries", "stock", 1))
                .expectStatus().isEqualTo(409)
                .expectBody()
                .jsonPath("$.code").isEqualTo("PRODUCT_ALREADY_EXISTS")
                .jsonPath("$.detail").isEqualTo("A product with the same name already exists in the store");
    }

    @Test
    void shouldRejectUnsupportedMediaType() {
        webTestClient.post().uri(PRODUCTS_URI, FRANCHISE_ID, STORE_ID)
                .contentType(MediaType.TEXT_PLAIN)
                .bodyValue("Fries")
                .exchange()
                .expectStatus().isEqualTo(415)
                .expectBody()
                .jsonPath("$.code").isEqualTo("UNSUPPORTED_MEDIA_TYPE");
    }

    @Test
    void shouldDeleteProductWithNoContent() {
        when(productUseCase.deleteProduct(FRANCHISE_ID, STORE_ID, PRODUCT_ID)).thenReturn(Mono.empty());

        delete(FRANCHISE_ID, STORE_ID, PRODUCT_ID)
                .expectStatus().isNoContent()
                .expectBody().isEmpty();
    }

    @Test
    void shouldRejectInvalidProductIdOnDelete() {
        delete(FRANCHISE_ID, STORE_ID, "123")
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.code").isEqualTo("INVALID_REQUEST")
                .jsonPath("$.errors[0].field").isEqualTo("productId")
                .jsonPath("$.errors[0].message").isEqualTo("Product id must be a valid ObjectId");

        verifyNoInteractions(productUseCase);
    }

    @Test
    void shouldRejectInvalidStoreIdOnDelete() {
        delete(FRANCHISE_ID, "not-an-object-id", PRODUCT_ID)
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors[0].field").isEqualTo("storeId");

        verifyNoInteractions(productUseCase);
    }

    @Test
    void shouldReturnNotFoundWhenDeletingProductThatIsNotInTheStore() {
        when(productUseCase.deleteProduct(FRANCHISE_ID, STORE_ID, PRODUCT_ID))
                .thenReturn(Mono.error(new BusinessException(BusinessErrorCode.PRODUCT_NOT_FOUND)));

        delete(FRANCHISE_ID, STORE_ID, PRODUCT_ID)
                .expectStatus().isNotFound()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.title").isEqualTo("Not Found")
                .jsonPath("$.detail").isEqualTo("Product was not found in the store")
                .jsonPath("$.code").isEqualTo("PRODUCT_NOT_FOUND")
                .jsonPath("$.instance").isEqualTo(
                        "/api/v1/franchises/" + FRANCHISE_ID + "/stores/" + STORE_ID + "/products/" + PRODUCT_ID);
    }

    @Test
    void shouldReturnNotFoundWhenDeletingFromStoreOfAnotherFranchise() {
        when(productUseCase.deleteProduct(FRANCHISE_ID, STORE_ID, PRODUCT_ID))
                .thenReturn(Mono.error(new BusinessException(BusinessErrorCode.STORE_NOT_FOUND)));

        delete(FRANCHISE_ID, STORE_ID, PRODUCT_ID)
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.code").isEqualTo("STORE_NOT_FOUND");
    }

    @Test
    void shouldUpdateProductStock() {
        when(productUseCase.updateProductStock(FRANCHISE_ID, STORE_ID, PRODUCT_ID, 120))
                .thenReturn(Mono.just(Product.builder().id(PRODUCT_ID).name("Double Burger").stock(120).storeId(STORE_ID).build()));

        patchStock(PRODUCT_ID, Map.of("stock", 120))
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.id").isEqualTo(PRODUCT_ID)
                .jsonPath("$.name").isEqualTo("Double Burger")
                .jsonPath("$.stock").isEqualTo(120)
                .jsonPath("$.storeId").isEqualTo(STORE_ID);
    }

    @Test
    void shouldAcceptZeroStockOnUpdate() {
        when(productUseCase.updateProductStock(FRANCHISE_ID, STORE_ID, PRODUCT_ID, 0))
                .thenReturn(Mono.just(Product.builder().id(PRODUCT_ID).name("Fries").stock(0).storeId(STORE_ID).build()));

        patchStock(PRODUCT_ID, Map.of("stock", 0))
                .expectStatus().isOk()
                .expectBody().jsonPath("$.stock").isEqualTo(0);
    }

    @Test
    void shouldRejectInvalidProductIdOnStockUpdate() {
        patchStock("123", Map.of("stock", 1))
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors[0].field").isEqualTo("productId")
                .jsonPath("$.errors[0].message").isEqualTo("Product id must be a valid ObjectId");

        verifyNoInteractions(productUseCase);
    }

    @Test
    void shouldRejectNegativeStockOnUpdate() {
        patchStock(PRODUCT_ID, Map.of("stock", -1))
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.code").isEqualTo("INVALID_REQUEST")
                .jsonPath("$.errors.length()").isEqualTo(1)
                .jsonPath("$.errors[0].field").isEqualTo("stock")
                .jsonPath("$.errors[0].message").isEqualTo("Product stock must be greater than or equal to 0");

        verifyNoInteractions(productUseCase);
    }

    @Test
    void shouldRejectMissingStockOnUpdate() {
        patchStock(PRODUCT_ID, Map.of())
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors[0].field").isEqualTo("stock")
                .jsonPath("$.errors[0].message").isEqualTo("Product stock is required");

        verifyNoInteractions(productUseCase);
    }

    @Test
    void shouldRejectDecimalStockOnUpdate() {
        patchStockRaw("{\"stock\": 10.5}")
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.code").isEqualTo("INVALID_REQUEST")
                .jsonPath("$.errors[0].field").isEqualTo("body");

        verifyNoInteractions(productUseCase);
    }

    @Test
    void shouldRejectTextStockOnUpdate() {
        patchStockRaw("{\"stock\": \"ten\"}")
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors[0].field").isEqualTo("body");

        verifyNoInteractions(productUseCase);
    }

    @Test
    void shouldRejectMissingBodyOnStockUpdate() {
        webTestClient.patch().uri(PRODUCTS_URI + "/{productId}/stock", FRANCHISE_ID, STORE_ID, PRODUCT_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors[0].field").isEqualTo("body")
                .jsonPath("$.errors[0].message").isEqualTo("Request body is required");

        verifyNoInteractions(productUseCase);
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingStockOfProductThatIsNotInTheStore() {
        when(productUseCase.updateProductStock(FRANCHISE_ID, STORE_ID, PRODUCT_ID, 120))
                .thenReturn(Mono.error(new BusinessException(BusinessErrorCode.PRODUCT_NOT_FOUND)));

        patchStock(PRODUCT_ID, Map.of("stock", 120))
                .expectStatus().isNotFound()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.detail").isEqualTo("Product was not found in the store")
                .jsonPath("$.code").isEqualTo("PRODUCT_NOT_FOUND")
                .jsonPath("$.instance").isEqualTo(
                        "/api/v1/franchises/" + FRANCHISE_ID + "/stores/" + STORE_ID + "/products/" + PRODUCT_ID + "/stock");
    }

    @Test
    void shouldRejectUnsupportedMediaTypeOnStockUpdate() {
        webTestClient.patch().uri(PRODUCTS_URI + "/{productId}/stock", FRANCHISE_ID, STORE_ID, PRODUCT_ID)
                .contentType(MediaType.TEXT_PLAIN)
                .bodyValue("120")
                .exchange()
                .expectStatus().isEqualTo(415)
                .expectBody()
                .jsonPath("$.code").isEqualTo("UNSUPPORTED_MEDIA_TYPE");

        verifyNoInteractions(productUseCase);
    }

    @Test
    void shouldReturnTheTopStockProductOfEachStore() {
        when(productUseCase.getTopStockProducts(FRANCHISE_ID)).thenReturn(Flux.just(
                StoreTopProduct.builder().storeId(STORE_ID).storeName("Downtown").product(PRODUCT).build()));

        getTopStockProducts(FRANCHISE_ID)
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].storeId").isEqualTo(STORE_ID)
                .jsonPath("$[0].storeName").isEqualTo("Downtown")
                .jsonPath("$[0].product.id").isEqualTo(PRODUCT_ID)
                .jsonPath("$[0].product.name").isEqualTo("Double Burger")
                .jsonPath("$[0].product.stock").isEqualTo(50)
                .jsonPath("$[0].product.storeId").doesNotExist();
    }

    @Test
    void shouldReturnAnEmptyListWhenNoStoreHasProducts() {
        when(productUseCase.getTopStockProducts(FRANCHISE_ID)).thenReturn(Flux.empty());

        getTopStockProducts(FRANCHISE_ID)
                .expectStatus().isOk()
                .expectBody().json("[]");
    }

    @Test
    void shouldRejectInvalidFranchiseIdOnTopStockProducts() {
        getTopStockProducts("not-an-object-id")
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.code").isEqualTo("INVALID_REQUEST")
                .jsonPath("$.errors[0].field").isEqualTo("franchiseId")
                .jsonPath("$.errors[0].message").isEqualTo("Franchise id must be a valid ObjectId");

        verifyNoInteractions(productUseCase);
    }

    @Test
    void shouldReturnNotFoundWhenAskingTopStockProductsOfMissingFranchise() {
        when(productUseCase.getTopStockProducts(FRANCHISE_ID))
                .thenReturn(Flux.error(new BusinessException(BusinessErrorCode.FRANCHISE_NOT_FOUND)));

        getTopStockProducts(FRANCHISE_ID)
                .expectStatus().isNotFound()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.code").isEqualTo("FRANCHISE_NOT_FOUND")
                .jsonPath("$.instance").isEqualTo("/api/v1/franchises/" + FRANCHISE_ID + "/stores/top-stock-products");
    }

    @Test
    void shouldRenameProduct() {
        when(productUseCase.updateProductName(FRANCHISE_ID, STORE_ID, PRODUCT_ID, "Double Cheeseburger"))
                .thenReturn(Mono.just(PRODUCT.toBuilder().name("Double Cheeseburger").build()));

        renameProduct(PRODUCT_ID, Map.of("name", "Double Cheeseburger"))
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.id").isEqualTo(PRODUCT_ID)
                .jsonPath("$.name").isEqualTo("Double Cheeseburger")
                .jsonPath("$.stock").isEqualTo(50)
                .jsonPath("$.storeId").isEqualTo(STORE_ID);
    }

    @Test
    void shouldRejectInvalidProductIdOnRename() {
        renameProduct("123", Map.of("name", "Double Cheeseburger"))
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors[0].field").isEqualTo("productId")
                .jsonPath("$.errors[0].message").isEqualTo("Product id must be a valid ObjectId");

        verifyNoInteractions(productUseCase);
    }

    @Test
    void shouldRejectBlankNameOnRename() {
        renameProduct(PRODUCT_ID, Map.of("name", " "))
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.code").isEqualTo("INVALID_REQUEST")
                .jsonPath("$.errors.length()").isEqualTo(1)
                .jsonPath("$.errors[0].field").isEqualTo("name")
                .jsonPath("$.errors[0].message").isEqualTo("Product name is required");

        verifyNoInteractions(productUseCase);
    }

    @Test
    void shouldRejectNameLongerThanMaxLengthOnRename() {
        renameProduct(PRODUCT_ID, Map.of("name", "a".repeat(101)))
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors[0].message").isEqualTo("Product name must have at most 100 characters");

        verifyNoInteractions(productUseCase);
    }

    @Test
    void shouldReturnNotFoundWhenRenamingProductThatIsNotInTheStore() {
        when(productUseCase.updateProductName(FRANCHISE_ID, STORE_ID, PRODUCT_ID, "Double Cheeseburger"))
                .thenReturn(Mono.error(new BusinessException(BusinessErrorCode.PRODUCT_NOT_FOUND)));

        renameProduct(PRODUCT_ID, Map.of("name", "Double Cheeseburger"))
                .expectStatus().isNotFound()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.code").isEqualTo("PRODUCT_NOT_FOUND")
                .jsonPath("$.instance").isEqualTo(
                        "/api/v1/franchises/" + FRANCHISE_ID + "/stores/" + STORE_ID + "/products/" + PRODUCT_ID + "/name");
    }

    @Test
    void shouldReturnConflictWhenRenamingToTheNameOfAnotherProduct() {
        when(productUseCase.updateProductName(FRANCHISE_ID, STORE_ID, PRODUCT_ID, "Fries"))
                .thenReturn(Mono.error(new BusinessException(BusinessErrorCode.PRODUCT_ALREADY_EXISTS)));

        renameProduct(PRODUCT_ID, Map.of("name", "Fries"))
                .expectStatus().isEqualTo(409)
                .expectBody()
                .jsonPath("$.code").isEqualTo("PRODUCT_ALREADY_EXISTS");
    }

    @Test
    void shouldRejectUnsupportedMediaTypeOnRename() {
        webTestClient.patch().uri(PRODUCTS_URI + "/{productId}/name", FRANCHISE_ID, STORE_ID, PRODUCT_ID)
                .contentType(MediaType.TEXT_PLAIN)
                .bodyValue("Double Cheeseburger")
                .exchange()
                .expectStatus().isEqualTo(415)
                .expectBody()
                .jsonPath("$.code").isEqualTo("UNSUPPORTED_MEDIA_TYPE");

        verifyNoInteractions(productUseCase);
    }

    private WebTestClient.ResponseSpec renameProduct(String productId, Map<String, Object> body) {
        return webTestClient.patch().uri(PRODUCTS_URI + "/{productId}/name", FRANCHISE_ID, STORE_ID, productId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .exchange();
    }

    private WebTestClient.ResponseSpec getTopStockProducts(String franchiseId) {
        return webTestClient.get().uri("/api/v1/franchises/{franchiseId}/stores/top-stock-products", franchiseId)
                .exchange();
    }

    private WebTestClient.ResponseSpec patchStock(String productId, Map<String, Object> body) {
        return webTestClient.patch().uri(PRODUCTS_URI + "/{productId}/stock", FRANCHISE_ID, STORE_ID, productId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .exchange();
    }

    private WebTestClient.ResponseSpec patchStockRaw(String body) {
        return webTestClient.patch().uri(PRODUCTS_URI + "/{productId}/stock", FRANCHISE_ID, STORE_ID, PRODUCT_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .exchange();
    }

    private WebTestClient.ResponseSpec delete(String franchiseId, String storeId, String productId) {
        return webTestClient.delete().uri(PRODUCTS_URI + "/{productId}", franchiseId, storeId, productId)
                .exchange();
    }

    private WebTestClient.ResponseSpec post(String franchiseId, String storeId, Map<String, Object> body) {
        return webTestClient.post().uri(PRODUCTS_URI, franchiseId, storeId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .exchange();
    }

    private WebTestClient.ResponseSpec postRaw(String body) {
        return webTestClient.post().uri(PRODUCTS_URI, FRANCHISE_ID, STORE_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .exchange();
    }
}
