package co.com.nequi;

import co.com.nequi.mongo.franchise.FranchiseDocument;
import co.com.nequi.mongo.store.StoreDocument;
import de.flapdoodle.embed.mongo.distribution.Version;
import de.flapdoodle.embed.mongo.transitions.Mongod;
import de.flapdoodle.embed.mongo.transitions.RunningMongodProcess;
import de.flapdoodle.reverse.TransitionWalker;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.data.mongodb.core.index.IndexInfo;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("local")
@Timeout(value = 3, unit = TimeUnit.MINUTES)
class ApiIntegrationTest {

    private static final String FRANCHISES = "/api/v1/franchises";

    private static TransitionWalker.ReachedState<RunningMongodProcess> mongod;

    @LocalServerPort
    private int port;

    @Autowired
    private ReactiveMongoTemplate mongoTemplate;

    private WebTestClient webTestClient;

    @BeforeAll
    static void startMongo() {
        mongod = Mongod.instance().start(Version.Main.V7_0);
    }

    @AfterAll
    static void stopMongo() {
        mongod.close();
    }

    @DynamicPropertySource
    static void mongoProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.mongodb.uri", () -> "mongodb://" + mongod.current().getServerAddress() + "/franchises");
    }

    @BeforeEach
    void setUpClient() {
        webTestClient = WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + port)
                .responseTimeout(Duration.ofSeconds(10))
                .build();
    }

    @Test
    void shouldCreateFranchiseAndPersistTrimmedName() {
        post(FRANCHISES, "  Integration Burgers  ")
                .expectStatus().isCreated()
                .expectHeader().exists("Location")
                .expectBody()
                .jsonPath("$.id").isNotEmpty()
                .jsonPath("$.name").isEqualTo("Integration Burgers");
    }

    @Test
    void shouldRejectDuplicatedFranchiseNameIgnoringCase() {
        createFranchise("Pizza Land");

        post(FRANCHISES, "  PIZZA land ")
                .expectStatus().isEqualTo(409)
                .expectBody().jsonPath("$.code").isEqualTo("FRANCHISE_ALREADY_EXISTS");
    }

    @Test
    void shouldBuildLocationFromForwardedHeadersBehindLoadBalancer() {
        webTestClient.post().uri(FRANCHISES)
                .header("X-Forwarded-Proto", "https")
                .header("X-Forwarded-Host", "api.example.com")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", "Forwarded Burgers"))
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().value("Location",
                        location -> assertThat(location).startsWith("https://api.example.com" + FRANCHISES + "/"));
    }

    @Test
    void shouldAddStoreToExistingFranchise() {
        String franchiseId = createFranchise("Store Burgers");

        post(storesOf(franchiseId), "  Downtown  ")
                .expectStatus().isCreated()
                .expectHeader().value("Location",
                        location -> assertThat(location).contains(storesOf(franchiseId) + "/"))
                .expectBody()
                .jsonPath("$.id").isNotEmpty()
                .jsonPath("$.name").isEqualTo("Downtown")
                .jsonPath("$.franchiseId").isEqualTo(franchiseId);
    }

    @Test
    void shouldRejectDuplicatedStoreNameInTheSameFranchiseIgnoringCase() {
        String franchiseId = createFranchise("Duplicated Store Burgers");
        post(storesOf(franchiseId), "Uptown").expectStatus().isCreated();

        post(storesOf(franchiseId), " UPTOWN ")
                .expectStatus().isEqualTo(409)
                .expectBody().jsonPath("$.code").isEqualTo("STORE_ALREADY_EXISTS");
    }

    @Test
    void shouldAllowTheSameStoreNameInDifferentFranchises() {
        String firstFranchiseId = createFranchise("First Shared Burgers");
        String secondFranchiseId = createFranchise("Second Shared Burgers");

        post(storesOf(firstFranchiseId), "Airport").expectStatus().isCreated();
        post(storesOf(secondFranchiseId), "Airport").expectStatus().isCreated();
    }

    @Test
    void shouldReturnNotFoundWhenAddingStoreToMissingFranchise() {
        post(storesOf(UUID.randomUUID().toString()), "Downtown")
                .expectStatus().isNotFound()
                .expectBody().jsonPath("$.code").isEqualTo("FRANCHISE_NOT_FOUND");
    }

    @Test
    void shouldCreateTheUniqueIndexesDeclaredOnTheDocuments() {
        assertUniqueIndex(FranchiseDocument.class, "uk_franchise_name_key");
        assertUniqueIndex(StoreDocument.class, "uk_store_franchise_name_key");
    }

    @Test
    void shouldExposeOpenApiDocumentationAndHealth() {
        webTestClient.get().uri("/v3/api-docs")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.paths['/api/v1/franchises'].post.operationId").isEqualTo("createFranchise")
                .jsonPath("$.paths['/api/v1/franchises/{franchiseId}/stores'].post.operationId").isEqualTo("addStore");

        webTestClient.get().uri("/actuator/health")
                .exchange()
                .expectStatus().isOk();
    }

    private WebTestClient.ResponseSpec post(String uri, String name) {
        return webTestClient.post().uri(uri)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", name))
                .exchange();
    }

    private String createFranchise(String name) {
        Map<?, ?> franchise = post(FRANCHISES, name)
                .expectStatus().isCreated()
                .expectBody(Map.class)
                .returnResult()
                .getResponseBody();
        return String.valueOf(Objects.requireNonNull(franchise).get("id"));
    }

    private static String storesOf(String franchiseId) {
        return FRANCHISES + "/" + franchiseId + "/stores";
    }

    private void assertUniqueIndex(Class<?> documentType, String indexName) {
        StepVerifier.create(mongoTemplate.indexOps(documentType).getIndexInfo()
                        .filter(index -> indexName.equals(index.getName()))
                        .next()
                        .repeatWhenEmpty(20, attempts -> attempts.delayElements(Duration.ofMillis(250))))
                .expectNextMatches(IndexInfo::isUnique)
                .verifyComplete();
    }
}
