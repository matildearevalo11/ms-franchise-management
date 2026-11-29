package co.com.nequi.api.franchise;

import co.com.nequi.api.RouterTestSupport;
import co.com.nequi.model.exception.BusinessErrorCode;
import co.com.nequi.model.exception.BusinessException;
import co.com.nequi.model.exception.TechnicalErrorCode;
import co.com.nequi.model.exception.TechnicalException;
import co.com.nequi.model.franchise.Franchise;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.concurrent.TimeoutException;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class FranchiseRouterTest extends RouterTestSupport {

    private static final String FRANCHISES_URI = "/api/v1/franchises";

    @Test
    void shouldCreateFranchise() {
        when(franchiseUseCase.createFranchise("Burger Town"))
                .thenReturn(Mono.just(Franchise.builder().id(FRANCHISE_ID).name("Burger Town").build()));

        webTestClient.post().uri(FRANCHISES_URI)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", "Burger Town"))
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectHeader().value("Location", location -> location.endsWith(FRANCHISES_URI + "/" + FRANCHISE_ID))
                .expectBody()
                .jsonPath("$.id").isEqualTo(FRANCHISE_ID)
                .jsonPath("$.name").isEqualTo("Burger Town");
    }

    @Test
    void shouldRenameFranchise() {
        when(franchiseUseCase.updateFranchiseName(FRANCHISE_ID, "Burger Town Premium"))
                .thenReturn(Mono.just(Franchise.builder().id(FRANCHISE_ID).name("Burger Town Premium").build()));

        rename(FRANCHISE_ID, Map.of("name", "Burger Town Premium"))
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.id").isEqualTo(FRANCHISE_ID)
                .jsonPath("$.name").isEqualTo("Burger Town Premium");
    }

    @Test
    void shouldRejectInvalidFranchiseIdOnRename() {
        rename("not-an-object-id", Map.of("name", "Burger Town Premium"))
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors[0].field").isEqualTo("franchiseId")
                .jsonPath("$.errors[0].message").isEqualTo("Franchise id must be a valid ObjectId");

        verifyNoInteractions(franchiseUseCase);
    }

    @Test
    void shouldRejectBlankNameOnRename() {
        rename(FRANCHISE_ID, Map.of("name", "  "))
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.code").isEqualTo("INVALID_REQUEST")
                .jsonPath("$.errors[0].field").isEqualTo("name")
                .jsonPath("$.errors[0].message").isEqualTo("Franchise name is required");

        verifyNoInteractions(franchiseUseCase);
    }

    @Test
    void shouldRejectMissingNameOnRename() {
        rename(FRANCHISE_ID, Map.of())
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors[0].message").isEqualTo("Franchise name is required");

        verifyNoInteractions(franchiseUseCase);
    }

    @Test
    void shouldRejectNameLongerThanMaxLengthOnRename() {
        rename(FRANCHISE_ID, Map.of("name", "a".repeat(101)))
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors[0].message").isEqualTo("Franchise name must have at most 100 characters");

        verifyNoInteractions(franchiseUseCase);
    }

    @Test
    void shouldReturnNotFoundWhenRenamingMissingFranchise() {
        when(franchiseUseCase.updateFranchiseName(FRANCHISE_ID, "Burger Town Premium"))
                .thenReturn(Mono.error(new BusinessException(BusinessErrorCode.FRANCHISE_NOT_FOUND)));

        rename(FRANCHISE_ID, Map.of("name", "Burger Town Premium"))
                .expectStatus().isNotFound()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.code").isEqualTo("FRANCHISE_NOT_FOUND")
                .jsonPath("$.instance").isEqualTo(FRANCHISES_URI + "/" + FRANCHISE_ID + "/name");
    }

    @Test
    void shouldReturnConflictWhenRenamingToANameOfAnotherFranchise() {
        when(franchiseUseCase.updateFranchiseName(FRANCHISE_ID, "Pizza Land"))
                .thenReturn(Mono.error(new BusinessException(BusinessErrorCode.FRANCHISE_ALREADY_EXISTS)));

        rename(FRANCHISE_ID, Map.of("name", "Pizza Land"))
                .expectStatus().isEqualTo(409)
                .expectBody()
                .jsonPath("$.code").isEqualTo("FRANCHISE_ALREADY_EXISTS");
    }

    @Test
    void shouldRejectUnsupportedMediaTypeOnRename() {
        webTestClient.patch().uri(FRANCHISES_URI + "/{franchiseId}/name", FRANCHISE_ID)
                .contentType(MediaType.TEXT_PLAIN)
                .bodyValue("Burger Town Premium")
                .exchange()
                .expectStatus().isEqualTo(415)
                .expectBody()
                .jsonPath("$.code").isEqualTo("UNSUPPORTED_MEDIA_TYPE");

        verifyNoInteractions(franchiseUseCase);
    }

    @Test
    void shouldRejectBlankNameAsProblemDetail() {
        webTestClient.post().uri(FRANCHISES_URI)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", "  "))
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.type").doesNotExist()
                .jsonPath("$.title").isEqualTo("Bad Request")
                .jsonPath("$.status").isEqualTo(400)
                .jsonPath("$.detail").isEqualTo("Request validation failed")
                .jsonPath("$.instance").isEqualTo(FRANCHISES_URI)
                .jsonPath("$.code").isEqualTo("INVALID_REQUEST")
                .jsonPath("$.timestamp").isEqualTo(FIXED_TIMESTAMP)
                .jsonPath("$.errors.length()").isEqualTo(1)
                .jsonPath("$.errors[0].field").isEqualTo("name")
                .jsonPath("$.errors[0].message").isEqualTo("Franchise name is required");

        verifyNoInteractions(franchiseUseCase);
    }

    @Test
    void shouldRejectMissingName() {
        webTestClient.post().uri(FRANCHISES_URI)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of())
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors[0].field").isEqualTo("name")
                .jsonPath("$.errors[0].message").isEqualTo("Franchise name is required");

        verifyNoInteractions(franchiseUseCase);
    }

    @Test
    void shouldRejectNameLongerThanMaxLength() {
        webTestClient.post().uri(FRANCHISES_URI)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", "a".repeat(101)))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors[0].field").isEqualTo("name")
                .jsonPath("$.errors[0].message").isEqualTo("Franchise name must have at most 100 characters");

        verifyNoInteractions(franchiseUseCase);
    }

    @Test
    void shouldAcceptNameWithMaxLength() {
        String name = "a".repeat(100);
        when(franchiseUseCase.createFranchise(name))
                .thenReturn(Mono.just(Franchise.builder().id(FRANCHISE_ID).name(name).build()));

        webTestClient.post().uri(FRANCHISES_URI)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", name))
                .exchange()
                .expectStatus().isCreated();
    }

    @Test
    void shouldRejectEmptyBody() {
        webTestClient.post().uri(FRANCHISES_URI)
                .contentType(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.code").isEqualTo("INVALID_REQUEST")
                .jsonPath("$.errors[0].field").isEqualTo("body")
                .jsonPath("$.errors[0].message").isEqualTo("Request body is required");
    }

    @Test
    void shouldRejectMalformedJson() {
        webTestClient.post().uri(FRANCHISES_URI)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"name\": ")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.code").isEqualTo("INVALID_REQUEST")
                .jsonPath("$.errors[0].field").isEqualTo("body")
                .jsonPath("$.errors[0].message").isEqualTo("Request body is malformed or has a field with the wrong type");
    }

    @Test
    void shouldRejectUnsupportedMediaType() {
        webTestClient.post().uri(FRANCHISES_URI)
                .contentType(MediaType.TEXT_PLAIN)
                .bodyValue("Burger Town")
                .exchange()
                .expectStatus().isEqualTo(415)
                .expectBody()
                .jsonPath("$.code").isEqualTo("UNSUPPORTED_MEDIA_TYPE")
                .jsonPath("$.errors").doesNotExist();
    }

    @Test
    void shouldReturnConflictWhenFranchiseAlreadyExists() {
        when(franchiseUseCase.createFranchise("Burger Town"))
                .thenReturn(Mono.error(new BusinessException(BusinessErrorCode.FRANCHISE_ALREADY_EXISTS)));

        webTestClient.post().uri(FRANCHISES_URI)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", "Burger Town"))
                .exchange()
                .expectStatus().isEqualTo(409)
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.title").isEqualTo("Conflict")
                .jsonPath("$.status").isEqualTo(409)
                .jsonPath("$.detail").isEqualTo("A franchise with the same name already exists")
                .jsonPath("$.instance").isEqualTo(FRANCHISES_URI)
                .jsonPath("$.code").isEqualTo("FRANCHISE_ALREADY_EXISTS")
                .jsonPath("$.timestamp").isEqualTo(FIXED_TIMESTAMP)
                .jsonPath("$.errors").doesNotExist();
    }

    @Test
    void shouldHideUnexpectedErrors() {
        when(franchiseUseCase.createFranchise(anyString())).thenReturn(Mono.error(new IllegalStateException("boom")));

        webTestClient.post().uri(FRANCHISES_URI)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", "Burger Town"))
                .exchange()
                .expectStatus().isEqualTo(500)
                .expectBody()
                .jsonPath("$.code").isEqualTo("INTERNAL_ERROR")
                .jsonPath("$.detail").isEqualTo("An unexpected error occurred");
    }

    @Test
    void shouldReturnServiceUnavailableWhenTheDatabaseIsDown() {
        when(franchiseUseCase.createFranchise("Burger Town")).thenReturn(Mono.error(
                new TechnicalException(TechnicalErrorCode.SERVICE_UNAVAILABLE, new IllegalStateException("circuit open"))));

        webTestClient.post().uri(FRANCHISES_URI)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", "Burger Town"))
                .exchange()
                .expectStatus().isEqualTo(503)
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.title").isEqualTo("Service Unavailable")
                .jsonPath("$.code").isEqualTo("SERVICE_UNAVAILABLE")
                .jsonPath("$.detail").isEqualTo("The service is temporarily unavailable, try again later")
                .jsonPath("$.instance").isEqualTo(FRANCHISES_URI)
                .jsonPath("$.timestamp").isEqualTo(FIXED_TIMESTAMP);
    }

    @Test
    void shouldReturnGatewayTimeoutWhenTheDatabaseTakesTooLong() {
        when(franchiseUseCase.updateFranchiseName(FRANCHISE_ID, "Burger Town Premium")).thenReturn(Mono.error(
                new TechnicalException(TechnicalErrorCode.TIMEOUT, new TimeoutException("2s elapsed"))));

        rename(FRANCHISE_ID, Map.of("name", "Burger Town Premium"))
                .expectStatus().isEqualTo(504)
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.title").isEqualTo("Gateway Timeout")
                .jsonPath("$.code").isEqualTo("TIMEOUT")
                .jsonPath("$.detail").isEqualTo("The operation took too long to complete");
    }

    private WebTestClient.ResponseSpec rename(String franchiseId, Map<String, Object> body) {
        return webTestClient.patch().uri(FRANCHISES_URI + "/{franchiseId}/name", franchiseId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .exchange();
    }
}
