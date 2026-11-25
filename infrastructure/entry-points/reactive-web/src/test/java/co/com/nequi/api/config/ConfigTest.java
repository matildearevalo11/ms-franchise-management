package co.com.nequi.api.config;

import co.com.nequi.api.RouterTestSupport;
import co.com.nequi.model.franchise.Franchise;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.util.Map;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

class ConfigTest extends RouterTestSupport {

    private static final String FRANCHISES_URL = "http://localhost:8080/api/v1/franchises";

    @BeforeEach
    void setUp() {
        when(franchiseUseCase.createFranchise(anyString()))
                .thenReturn(Mono.just(Franchise.builder().id(FRANCHISE_ID).name("Burger Town").build()));
    }

    @Test
    void shouldAddSecurityHeaders() {
        createFranchise(FRANCHISES_URL)
                .expectHeader().valueEquals("Content-Security-Policy",
                        "default-src 'self'; style-src 'self' 'unsafe-inline'; img-src 'self' data:; "
                                + "frame-ancestors 'none'; form-action 'self'")
                .expectHeader().valueEquals("X-Content-Type-Options", "nosniff")
                .expectHeader().valueEquals("Cache-Control", "no-store")
                .expectHeader().valueEquals("Referrer-Policy", "strict-origin-when-cross-origin")
                .expectHeader().doesNotExist("Server");
    }

    @Test
    void shouldNotSendStrictTransportSecurityOverHttp() {
        createFranchise(FRANCHISES_URL)
                .expectHeader().doesNotExist("Strict-Transport-Security");
    }

    @Test
    void shouldSendStrictTransportSecurityOverHttps() {
        createFranchise("https://localhost:8443/api/v1/franchises")
                .expectHeader().valueEquals("Strict-Transport-Security", "max-age=31536000; includeSubDomains");
    }

    @Test
    void shouldAllowPreflightFromConfiguredOrigin() {
        webTestClient.options().uri(FRANCHISES_URL)
                .header("Origin", "http://localhost:4200")
                .header("Access-Control-Request-Method", "POST")
                .header("Access-Control-Request-Headers", "Content-Type")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().valueEquals("Access-Control-Allow-Origin", "http://localhost:4200");
    }

    @Test
    void shouldRejectPreflightFromUnknownOrigin() {
        webTestClient.options().uri(FRANCHISES_URL)
                .header("Origin", "http://evil.example.com")
                .header("Access-Control-Request-Method", "POST")
                .exchange()
                .expectStatus().isForbidden();
    }

    @Test
    void shouldRejectPreflightWithMethodNotAllowed() {
        webTestClient.options().uri(FRANCHISES_URL)
                .header("Origin", "http://localhost:4200")
                .header("Access-Control-Request-Method", "PUT")
                .exchange()
                .expectStatus().isForbidden();
    }

    private WebTestClient.ResponseSpec createFranchise(String url) {
        return webTestClient.post().uri(url)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", "Burger Town"))
                .exchange()
                .expectStatus().isCreated();
    }
}
