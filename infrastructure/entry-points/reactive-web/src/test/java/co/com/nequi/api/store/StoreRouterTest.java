package co.com.nequi.api.store;

import co.com.nequi.api.RouterTestSupport;
import co.com.nequi.model.exception.BusinessErrorCode;
import co.com.nequi.model.exception.BusinessException;
import co.com.nequi.model.store.Store;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.util.Map;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class StoreRouterTest extends RouterTestSupport {

    private static final String STORES_URI = "/api/v1/franchises/{franchiseId}/stores";
    private static final Store STORE = Store.builder().id(STORE_ID).name("Downtown").franchiseId(FRANCHISE_ID).build();

    @Test
    void shouldAddStore() {
        when(storeUseCase.addStore(FRANCHISE_ID, "Downtown")).thenReturn(Mono.just(STORE));

        webTestClient.post().uri(STORES_URI, FRANCHISE_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", "Downtown"))
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectHeader().value("Location", location ->
                        location.endsWith("/api/v1/franchises/" + FRANCHISE_ID + "/stores/" + STORE_ID))
                .expectBody()
                .jsonPath("$.id").isEqualTo(STORE_ID)
                .jsonPath("$.name").isEqualTo("Downtown")
                .jsonPath("$.franchiseId").isEqualTo(FRANCHISE_ID);
    }

    @Test
    void shouldRejectInvalidFranchiseId() {
        webTestClient.post().uri(STORES_URI, "not-an-object-id")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", "Downtown"))
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.code").isEqualTo("INVALID_REQUEST")
                .jsonPath("$.instance").isEqualTo("/api/v1/franchises/not-an-object-id/stores")
                .jsonPath("$.errors[0].field").isEqualTo("franchiseId")
                .jsonPath("$.errors[0].message").isEqualTo("Franchise id must be a valid ObjectId");

        verifyNoInteractions(storeUseCase);
    }

    @Test
    void shouldRejectBlankName() {
        webTestClient.post().uri(STORES_URI, FRANCHISE_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", " "))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors[0].field").isEqualTo("name")
                .jsonPath("$.errors[0].message").isEqualTo("Store name is required");

        verifyNoInteractions(storeUseCase);
    }

    @Test
    void shouldRejectNameLongerThanMaxLength() {
        webTestClient.post().uri(STORES_URI, FRANCHISE_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", "a".repeat(101)))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors[0].message").isEqualTo("Store name must have at most 100 characters");

        verifyNoInteractions(storeUseCase);
    }

    @Test
    void shouldRejectEmptyBody() {
        webTestClient.post().uri(STORES_URI, FRANCHISE_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors[0].field").isEqualTo("body");
    }

    @Test
    void shouldReturnNotFoundWhenFranchiseDoesNotExist() {
        when(storeUseCase.addStore(FRANCHISE_ID, "Downtown"))
                .thenReturn(Mono.error(new BusinessException(BusinessErrorCode.FRANCHISE_NOT_FOUND)));

        webTestClient.post().uri(STORES_URI, FRANCHISE_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", "Downtown"))
                .exchange()
                .expectStatus().isNotFound()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.title").isEqualTo("Not Found")
                .jsonPath("$.detail").isEqualTo("Franchise was not found")
                .jsonPath("$.code").isEqualTo("FRANCHISE_NOT_FOUND")
                .jsonPath("$.timestamp").isEqualTo(FIXED_TIMESTAMP);
    }

    @Test
    void shouldReturnConflictWhenStoreNameIsTaken() {
        when(storeUseCase.addStore(FRANCHISE_ID, "Downtown"))
                .thenReturn(Mono.error(new BusinessException(BusinessErrorCode.STORE_ALREADY_EXISTS)));

        webTestClient.post().uri(STORES_URI, FRANCHISE_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", "Downtown"))
                .exchange()
                .expectStatus().isEqualTo(409)
                .expectBody()
                .jsonPath("$.code").isEqualTo("STORE_ALREADY_EXISTS")
                .jsonPath("$.detail").isEqualTo("A store with the same name already exists in the franchise");
    }

    @Test
    void shouldRejectUnsupportedMediaType() {
        webTestClient.post().uri(STORES_URI, FRANCHISE_ID)
                .contentType(MediaType.TEXT_PLAIN)
                .bodyValue("Downtown")
                .exchange()
                .expectStatus().isEqualTo(415)
                .expectBody()
                .jsonPath("$.code").isEqualTo("UNSUPPORTED_MEDIA_TYPE");
    }

    @Test
    void shouldRenameStore() {
        when(storeUseCase.updateStoreName(FRANCHISE_ID, STORE_ID, "Historic Downtown"))
                .thenReturn(Mono.just(Store.builder().id(STORE_ID).name("Historic Downtown").franchiseId(FRANCHISE_ID).build()));

        rename(FRANCHISE_ID, STORE_ID, Map.of("name", "Historic Downtown"))
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.id").isEqualTo(STORE_ID)
                .jsonPath("$.name").isEqualTo("Historic Downtown")
                .jsonPath("$.franchiseId").isEqualTo(FRANCHISE_ID);
    }

    @Test
    void shouldRejectInvalidStoreIdOnRename() {
        rename(FRANCHISE_ID, "123", Map.of("name", "Historic Downtown"))
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors[0].field").isEqualTo("storeId")
                .jsonPath("$.errors[0].message").isEqualTo("Store id must be a valid ObjectId");

        verifyNoInteractions(storeUseCase);
    }

    @Test
    void shouldRejectInvalidFranchiseIdOnRename() {
        rename("not-an-object-id", STORE_ID, Map.of("name", "Historic Downtown"))
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors[0].field").isEqualTo("franchiseId");

        verifyNoInteractions(storeUseCase);
    }

    @Test
    void shouldRejectBlankNameOnRename() {
        rename(FRANCHISE_ID, STORE_ID, Map.of("name", " "))
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.code").isEqualTo("INVALID_REQUEST")
                .jsonPath("$.errors[0].field").isEqualTo("name")
                .jsonPath("$.errors[0].message").isEqualTo("Store name is required");

        verifyNoInteractions(storeUseCase);
    }

    @Test
    void shouldRejectNameLongerThanMaxLengthOnRename() {
        rename(FRANCHISE_ID, STORE_ID, Map.of("name", "a".repeat(101)))
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors[0].message").isEqualTo("Store name must have at most 100 characters");

        verifyNoInteractions(storeUseCase);
    }

    @Test
    void shouldReturnNotFoundWhenRenamingStoreOfAnotherFranchise() {
        when(storeUseCase.updateStoreName(FRANCHISE_ID, STORE_ID, "Historic Downtown"))
                .thenReturn(Mono.error(new BusinessException(BusinessErrorCode.STORE_NOT_FOUND)));

        rename(FRANCHISE_ID, STORE_ID, Map.of("name", "Historic Downtown"))
                .expectStatus().isNotFound()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.code").isEqualTo("STORE_NOT_FOUND")
                .jsonPath("$.detail").isEqualTo("Store was not found in the franchise")
                .jsonPath("$.instance").isEqualTo("/api/v1/franchises/" + FRANCHISE_ID + "/stores/" + STORE_ID + "/name");
    }

    @Test
    void shouldReturnConflictWhenRenamingToTheNameOfAnotherStore() {
        when(storeUseCase.updateStoreName(FRANCHISE_ID, STORE_ID, "Uptown"))
                .thenReturn(Mono.error(new BusinessException(BusinessErrorCode.STORE_ALREADY_EXISTS)));

        rename(FRANCHISE_ID, STORE_ID, Map.of("name", "Uptown"))
                .expectStatus().isEqualTo(409)
                .expectBody()
                .jsonPath("$.code").isEqualTo("STORE_ALREADY_EXISTS");
    }

    @Test
    void shouldRejectUnsupportedMediaTypeOnRename() {
        webTestClient.patch().uri(STORES_URI + "/{storeId}/name", FRANCHISE_ID, STORE_ID)
                .contentType(MediaType.TEXT_PLAIN)
                .bodyValue("Historic Downtown")
                .exchange()
                .expectStatus().isEqualTo(415)
                .expectBody()
                .jsonPath("$.code").isEqualTo("UNSUPPORTED_MEDIA_TYPE");

        verifyNoInteractions(storeUseCase);
    }

    private WebTestClient.ResponseSpec rename(String franchiseId, String storeId, Map<String, Object> body) {
        return webTestClient.patch().uri(STORES_URI + "/{storeId}/name", franchiseId, storeId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .exchange();
    }
}
