package co.com.nequi;

import co.com.nequi.mongo.franchise.FranchiseDocument;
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
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.index.IndexInfo;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("local")
@Timeout(value = 3, unit = TimeUnit.MINUTES)
class FranchiseApiIntegrationTest {

    private static final String FRANCHISE_NAME_INDEX = "uk_franchise_name_key";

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
        webTestClient.post().uri("/api/v1/franchises")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", "  Integration Burgers  "))
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().exists("Location")
                .expectBody()
                .jsonPath("$.id").isNotEmpty()
                .jsonPath("$.name").isEqualTo("Integration Burgers");
    }

    @Test
    void shouldRejectDuplicatedFranchiseNameIgnoringCase() {
        webTestClient.post().uri("/api/v1/franchises")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", "Pizza Land"))
                .exchange()
                .expectStatus().isCreated();

        webTestClient.post().uri("/api/v1/franchises")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", "  PIZZA land "))
                .exchange()
                .expectStatus().isEqualTo(409)
                .expectBody().jsonPath("$.code").isEqualTo("FRANCHISE_ALREADY_EXISTS");
    }

    @Test
    void shouldBuildLocationFromForwardedHeadersBehindLoadBalancer() {
        webTestClient.post().uri("/api/v1/franchises")
                .header("X-Forwarded-Proto", "https")
                .header("X-Forwarded-Host", "api.example.com")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", "Forwarded Burgers"))
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().value("Location",
                        location -> assertThat(location)
                                .startsWith("https://api.example.com/api/v1/franchises/"));
    }

    @Test
    void shouldCreateUniqueIndexOnFranchiseNameKey() {
        StepVerifier.create(mongoTemplate.indexOps(FranchiseDocument.class).getIndexInfo()
                        .filter(index -> FRANCHISE_NAME_INDEX.equals(index.getName()))
                        .next()
                        .repeatWhenEmpty(20, attempts -> attempts.delayElements(Duration.ofMillis(250))))
                .expectNextMatches(IndexInfo::isUnique)
                .verifyComplete();
    }

    @Test
    void shouldExposeOpenApiDocumentationAndHealth() {
        webTestClient.get().uri("/v3/api-docs")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.paths['/api/v1/franchises'].post.operationId").isEqualTo("createFranchise");

        webTestClient.get().uri("/actuator/health")
                .exchange()
                .expectStatus().isOk();
    }
}
