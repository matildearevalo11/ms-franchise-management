package co.com.nequi;

import co.com.nequi.mongo.franchise.FranchiseDocument;
import co.com.nequi.mongo.product.ProductDocument;
import co.com.nequi.mongo.store.StoreDocument;
import de.flapdoodle.embed.mongo.distribution.Version;
import de.flapdoodle.embed.mongo.transitions.Mongod;
import de.flapdoodle.embed.mongo.transitions.RunningMongodProcess;
import de.flapdoodle.reverse.TransitionWalker;
import org.bson.types.ObjectId;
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
import java.util.Objects;
import java.util.concurrent.TimeUnit;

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
    void shouldCreateFranchiseWithAnObjectIdGeneratedByMongoDb() {
        post(FRANCHISES, named("  Integration Burgers  "))
                .expectStatus().isCreated()
                .expectHeader().exists("Location")
                .expectBody()
                .jsonPath("$.id").value(id -> assertThat(ObjectId.isValid(String.valueOf(id))).isTrue())
                .jsonPath("$.name").isEqualTo("Integration Burgers");
    }

    @Test
    void shouldRejectDuplicatedFranchiseNameIgnoringCase() {
        createFranchise("Pizza Land");

        post(FRANCHISES, named("  PIZZA land "))
                .expectStatus().isEqualTo(409)
                .expectBody().jsonPath("$.code").isEqualTo("FRANCHISE_ALREADY_EXISTS");
    }

    @Test
    void shouldBuildLocationFromForwardedHeadersBehindLoadBalancer() {
        webTestClient.post().uri(FRANCHISES)
                .header("X-Forwarded-Proto", "https")
                .header("X-Forwarded-Host", "api.example.com")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(named("Forwarded Burgers"))
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().value("Location",
                        location -> assertThat(location).startsWith("https://api.example.com" + FRANCHISES + "/"));
    }

    @Test
    void shouldRenameFranchiseAndAllowSendingTheSameNameAgain() {
        String nameUri = FRANCHISES + "/" + createFranchise("Rename Burgers") + "/name";

        patch(nameUri, named("  Rename Burgers Premium  "))
                .expectStatus().isOk()
                .expectBody().jsonPath("$.name").isEqualTo("Rename Burgers Premium");

        patch(nameUri, named("RENAME burgers premium"))
                .expectStatus().isOk()
                .expectBody().jsonPath("$.name").isEqualTo("RENAME burgers premium");
    }

    @Test
    void shouldRejectRenamingFranchiseToTheNameOfAnotherFranchise() {
        createFranchise("Taken Burgers");
        String franchiseId = createFranchise("Free Burgers");

        patch(FRANCHISES + "/" + franchiseId + "/name", named(" taken BURGERS "))
                .expectStatus().isEqualTo(409)
                .expectBody().jsonPath("$.code").isEqualTo("FRANCHISE_ALREADY_EXISTS");
    }

    @Test
    void shouldFreeTheOldFranchiseNameAfterRenaming() {
        String franchiseId = createFranchise("Old Name Burgers");

        patch(FRANCHISES + "/" + franchiseId + "/name", named("New Name Burgers")).expectStatus().isOk();

        post(FRANCHISES, named("Old Name Burgers")).expectStatus().isCreated();
        post(FRANCHISES, named("new name burgers")).expectStatus().isEqualTo(409);
    }

    @Test
    void shouldReturnNotFoundWhenRenamingMissingFranchise() {
        patch(FRANCHISES + "/" + new ObjectId().toHexString() + "/name", named("Ghost Burgers"))
                .expectStatus().isNotFound()
                .expectBody().jsonPath("$.code").isEqualTo("FRANCHISE_NOT_FOUND");
    }

    @Test
    void shouldAddStoreToExistingFranchise() {
        String franchiseId = createFranchise("Store Burgers");

        post(storesOf(franchiseId), named("  Downtown  "))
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
        createStore(franchiseId, "Uptown");

        post(storesOf(franchiseId), named(" UPTOWN "))
                .expectStatus().isEqualTo(409)
                .expectBody().jsonPath("$.code").isEqualTo("STORE_ALREADY_EXISTS");
    }

    @Test
    void shouldAllowTheSameStoreNameInDifferentFranchises() {
        createStore(createFranchise("First Shared Burgers"), "Airport");

        post(storesOf(createFranchise("Second Shared Burgers")), named("Airport"))
                .expectStatus().isCreated();
    }

    @Test
    void shouldReturnNotFoundWhenAddingStoreToMissingFranchise() {
        post(storesOf(new ObjectId().toHexString()), named("Downtown"))
                .expectStatus().isNotFound()
                .expectBody().jsonPath("$.code").isEqualTo("FRANCHISE_NOT_FOUND");
    }

    @Test
    void shouldRenameStoreAndAllowSendingTheSameNameAgain() {
        String franchiseId = createFranchise("Rename Store Burgers");
        String nameUri = storesOf(franchiseId) + "/" + createStore(franchiseId, "Downtown") + "/name";

        patch(nameUri, named("  Historic Downtown  "))
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("Historic Downtown")
                .jsonPath("$.franchiseId").isEqualTo(franchiseId);

        patch(nameUri, named("HISTORIC downtown"))
                .expectStatus().isOk()
                .expectBody().jsonPath("$.name").isEqualTo("HISTORIC downtown");
    }

    @Test
    void shouldRejectRenamingStoreToTheNameOfAnotherStoreOfTheSameFranchise() {
        String franchiseId = createFranchise("Taken Store Burgers");
        createStore(franchiseId, "Uptown");
        String storeId = createStore(franchiseId, "Downtown");

        patch(storesOf(franchiseId) + "/" + storeId + "/name", named(" UPTOWN "))
                .expectStatus().isEqualTo(409)
                .expectBody().jsonPath("$.code").isEqualTo("STORE_ALREADY_EXISTS");
    }

    @Test
    void shouldAllowRenamingStoreToTheNameOfAStoreOfAnotherFranchise() {
        createStore(createFranchise("Other Store Burgers"), "Airport");
        String franchiseId = createFranchise("Own Store Burgers");
        String storeId = createStore(franchiseId, "Downtown");

        patch(storesOf(franchiseId) + "/" + storeId + "/name", named("Airport"))
                .expectStatus().isOk();
    }

    @Test
    void shouldReturnNotFoundWhenRenamingStoreThroughAnotherFranchise() {
        String storeOfAnotherFranchise = createStore(createFranchise("Owner Store Burgers"), "Downtown");

        patch(storesOf(createFranchise("Intruder Store Burgers")) + "/" + storeOfAnotherFranchise + "/name", named("Hijacked"))
                .expectStatus().isNotFound()
                .expectBody().jsonPath("$.code").isEqualTo("STORE_NOT_FOUND");
    }

    @Test
    void shouldAddProductToStoreOfTheFranchise() {
        String franchiseId = createFranchise("Product Burgers");
        String storeId = createStore(franchiseId, "Downtown");

        post(productsOf(franchiseId, storeId), product("  Double Burger  ", 50))
                .expectStatus().isCreated()
                .expectHeader().value("Location",
                        location -> assertThat(location).contains(productsOf(franchiseId, storeId) + "/"))
                .expectBody()
                .jsonPath("$.id").isNotEmpty()
                .jsonPath("$.name").isEqualTo("Double Burger")
                .jsonPath("$.stock").isEqualTo(50)
                .jsonPath("$.storeId").isEqualTo(storeId);
    }

    @Test
    void shouldRejectDuplicatedProductNameInTheSameStoreIgnoringCase() {
        String franchiseId = createFranchise("Duplicated Product Burgers");
        String storeId = createStore(franchiseId, "Downtown");
        post(productsOf(franchiseId, storeId), product("Fries", 10)).expectStatus().isCreated();

        post(productsOf(franchiseId, storeId), product(" FRIES ", 5))
                .expectStatus().isEqualTo(409)
                .expectBody().jsonPath("$.code").isEqualTo("PRODUCT_ALREADY_EXISTS");
    }

    @Test
    void shouldAllowTheSameProductNameInDifferentStores() {
        String franchiseId = createFranchise("Shared Product Burgers");
        post(productsOf(franchiseId, createStore(franchiseId, "North")), product("Soda", 1)).expectStatus().isCreated();

        post(productsOf(franchiseId, createStore(franchiseId, "South")), product("Soda", 1))
                .expectStatus().isCreated();
    }

    @Test
    void shouldReturnNotFoundWhenTheStoreBelongsToAnotherFranchise() {
        String storeOfAnotherFranchise = createStore(createFranchise("Owner Burgers"), "Downtown");

        post(productsOf(createFranchise("Other Burgers"), storeOfAnotherFranchise), product("Fries", 1))
                .expectStatus().isNotFound()
                .expectBody().jsonPath("$.code").isEqualTo("STORE_NOT_FOUND");
    }

    @Test
    void shouldRejectDecimalStock() {
        String franchiseId = createFranchise("Decimal Burgers");
        String storeId = createStore(franchiseId, "Downtown");

        webTestClient.post().uri(productsOf(franchiseId, storeId))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"name\": \"Fries\", \"stock\": 10.5}")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.code").isEqualTo("INVALID_REQUEST");
    }

    @Test
    void shouldDeleteProductAndReturnNotFoundWhenDeletingItAgain() {
        String franchiseId = createFranchise("Delete Burgers");
        String storeId = createStore(franchiseId, "Downtown");
        String productUri = productsOf(franchiseId, storeId) + "/" + createProduct(franchiseId, storeId, "Fries");

        webTestClient.delete().uri(productUri)
                .exchange()
                .expectStatus().isNoContent()
                .expectBody().isEmpty();

        webTestClient.delete().uri(productUri)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody().jsonPath("$.code").isEqualTo("PRODUCT_NOT_FOUND");
    }

    @Test
    void shouldAllowReusingTheNameOfADeletedProduct() {
        String franchiseId = createFranchise("Reuse Burgers");
        String storeId = createStore(franchiseId, "Downtown");
        String productId = createProduct(franchiseId, storeId, "Fries");

        webTestClient.delete().uri(productsOf(franchiseId, storeId) + "/" + productId)
                .exchange()
                .expectStatus().isNoContent();

        post(productsOf(franchiseId, storeId), product("Fries", 3)).expectStatus().isCreated();
    }

    @Test
    void shouldNotDeleteProductThroughAnotherStore() {
        String franchiseId = createFranchise("Cross Store Burgers");
        String ownerStoreId = createStore(franchiseId, "Owner");
        String otherStoreId = createStore(franchiseId, "Other");
        String productId = createProduct(franchiseId, ownerStoreId, "Fries");

        webTestClient.delete().uri(productsOf(franchiseId, otherStoreId) + "/" + productId)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody().jsonPath("$.code").isEqualTo("PRODUCT_NOT_FOUND");

        post(productsOf(franchiseId, ownerStoreId), product("Fries", 1))
                .expectStatus().isEqualTo(409);
    }

    @Test
    void shouldReplaceTheStockAndKeepItWhenSendingTheSameValue() {
        String franchiseId = createFranchise("Stock Burgers");
        String storeId = createStore(franchiseId, "Downtown");
        String stockUri = productsOf(franchiseId, storeId) + "/" + createProduct(franchiseId, storeId, "Fries") + "/stock";

        patch(stockUri, Map.of("stock", 120))
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("Fries")
                .jsonPath("$.stock").isEqualTo(120)
                .jsonPath("$.storeId").isEqualTo(storeId);

        patch(stockUri, Map.of("stock", 120))
                .expectStatus().isOk()
                .expectBody().jsonPath("$.stock").isEqualTo(120);
    }

    @Test
    void shouldKeepTheProductNameUniqueAfterUpdatingItsStock() {
        String franchiseId = createFranchise("Unique Stock Burgers");
        String storeId = createStore(franchiseId, "Downtown");
        String productId = createProduct(franchiseId, storeId, "Fries");

        patch(productsOf(franchiseId, storeId) + "/" + productId + "/stock", Map.of("stock", 0))
                .expectStatus().isOk();

        post(productsOf(franchiseId, storeId), product(" fries ", 1))
                .expectStatus().isEqualTo(409)
                .expectBody().jsonPath("$.code").isEqualTo("PRODUCT_ALREADY_EXISTS");
    }

    @Test
    void shouldNotUpdateStockThroughAnotherStore() {
        String franchiseId = createFranchise("Cross Stock Burgers");
        String ownerStoreId = createStore(franchiseId, "Owner");
        String otherStoreId = createStore(franchiseId, "Other");
        String productId = createProduct(franchiseId, ownerStoreId, "Fries");

        patch(productsOf(franchiseId, otherStoreId) + "/" + productId + "/stock", Map.of("stock", 99))
                .expectStatus().isNotFound()
                .expectBody().jsonPath("$.code").isEqualTo("PRODUCT_NOT_FOUND");
    }

    @Test
    void shouldRejectDecimalStockWithoutChangingTheStock() {
        String franchiseId = createFranchise("Decimal Stock Burgers");
        String storeId = createStore(franchiseId, "Downtown");
        String productId = createProduct(franchiseId, storeId, "Fries");

        webTestClient.patch().uri(productsOf(franchiseId, storeId) + "/" + productId + "/stock")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"stock\": 10.5}")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.code").isEqualTo("INVALID_REQUEST");

        StepVerifier.create(mongoTemplate.findById(productId, ProductDocument.class).map(ProductDocument::getStock))
                .expectNext(10)
                .verifyComplete();
    }

    @Test
    void shouldRenameProductKeepingItsStockAndAllowSendingTheSameNameAgain() {
        String franchiseId = createFranchise("Rename Product Burgers");
        String storeId = createStore(franchiseId, "Downtown");
        String nameUri = productsOf(franchiseId, storeId) + "/" + createProduct(franchiseId, storeId, "Double Burger") + "/name";

        patch(nameUri, named("  Double Cheeseburger  "))
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("Double Cheeseburger")
                .jsonPath("$.stock").isEqualTo(10)
                .jsonPath("$.storeId").isEqualTo(storeId);

        patch(nameUri, named("DOUBLE cheeseburger"))
                .expectStatus().isOk()
                .expectBody().jsonPath("$.name").isEqualTo("DOUBLE cheeseburger");
    }

    @Test
    void shouldRejectRenamingProductToTheNameOfAnotherProductOfTheSameStore() {
        String franchiseId = createFranchise("Taken Product Burgers");
        String storeId = createStore(franchiseId, "Downtown");
        createProduct(franchiseId, storeId, "Fries");
        String productId = createProduct(franchiseId, storeId, "Soda");

        patch(productsOf(franchiseId, storeId) + "/" + productId + "/name", named(" FRIES "))
                .expectStatus().isEqualTo(409)
                .expectBody().jsonPath("$.code").isEqualTo("PRODUCT_ALREADY_EXISTS");
    }

    @Test
    void shouldFreeTheOldProductNameAfterRenaming() {
        String franchiseId = createFranchise("Old Product Burgers");
        String storeId = createStore(franchiseId, "Downtown");
        String productId = createProduct(franchiseId, storeId, "Fries");

        patch(productsOf(franchiseId, storeId) + "/" + productId + "/name", named("Curly Fries")).expectStatus().isOk();

        post(productsOf(franchiseId, storeId), product("Fries", 1)).expectStatus().isCreated();
        post(productsOf(franchiseId, storeId), product("curly fries", 1)).expectStatus().isEqualTo(409);
    }

    @Test
    void shouldNotRenameProductThroughAnotherStore() {
        String franchiseId = createFranchise("Cross Rename Burgers");
        String ownerStoreId = createStore(franchiseId, "Owner");
        String otherStoreId = createStore(franchiseId, "Other");
        String productId = createProduct(franchiseId, ownerStoreId, "Fries");

        patch(productsOf(franchiseId, otherStoreId) + "/" + productId + "/name", named("Stolen Fries"))
                .expectStatus().isNotFound()
                .expectBody().jsonPath("$.code").isEqualTo("PRODUCT_NOT_FOUND");
    }

    @Test
    void shouldReturnTheTopStockProductOfEachStoreSortedByStoreName() {
        String franchiseId = createFranchise("Top Stock Burgers");
        String uptownId = createStore(franchiseId, "uptown");
        String downtownId = createStore(franchiseId, "Downtown");
        createStore(franchiseId, "Airport");
        post(productsOf(franchiseId, uptownId), product("Soda", 30)).expectStatus().isCreated();
        String friesId = createdId(post(productsOf(franchiseId, uptownId), product("Large Fries", 80)));
        post(productsOf(franchiseId, downtownId), product("Salad", 5)).expectStatus().isCreated();
        String burgerId = createdId(post(productsOf(franchiseId, downtownId), product("Double Burger", 120)));

        webTestClient.get().uri(topStockProductsOf(franchiseId))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(2)
                .jsonPath("$[0].storeId").isEqualTo(downtownId)
                .jsonPath("$[0].storeName").isEqualTo("Downtown")
                .jsonPath("$[0].product.id").isEqualTo(burgerId)
                .jsonPath("$[0].product.name").isEqualTo("Double Burger")
                .jsonPath("$[0].product.stock").isEqualTo(120)
                .jsonPath("$[1].storeId").isEqualTo(uptownId)
                .jsonPath("$[1].storeName").isEqualTo("uptown")
                .jsonPath("$[1].product.id").isEqualTo(friesId)
                .jsonPath("$[1].product.stock").isEqualTo(80);
    }

    @Test
    void shouldBreakStockTiesWithTheAlphabeticallyFirstNameIgnoringCase() {
        String franchiseId = createFranchise("Tie Burgers");
        String storeId = createStore(franchiseId, "Downtown");
        post(productsOf(franchiseId, storeId), product("Banana Shake", 40)).expectStatus().isCreated();
        post(productsOf(franchiseId, storeId), product("apple Pie", 40)).expectStatus().isCreated();
        post(productsOf(franchiseId, storeId), product("Cookie", 10)).expectStatus().isCreated();

        webTestClient.get().uri(topStockProductsOf(franchiseId))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].product.name").isEqualTo("apple Pie");
    }

    @Test
    void shouldIncludeAStoreWhoseOnlyProductHasZeroStock() {
        String franchiseId = createFranchise("Sold Out Burgers");
        String storeId = createStore(franchiseId, "Downtown");
        post(productsOf(franchiseId, storeId), product("Fries", 0)).expectStatus().isCreated();

        webTestClient.get().uri(topStockProductsOf(franchiseId))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].product.stock").isEqualTo(0);
    }

    @Test
    void shouldReturnAnEmptyListForAFranchiseWithoutStores() {
        webTestClient.get().uri(topStockProductsOf(createFranchise("Lonely Burgers")))
                .exchange()
                .expectStatus().isOk()
                .expectBody().json("[]");
    }

    @Test
    void shouldReturnNotFoundForTopStockProductsOfMissingFranchise() {
        webTestClient.get().uri(topStockProductsOf(new ObjectId().toHexString()))
                .exchange()
                .expectStatus().isNotFound()
                .expectBody().jsonPath("$.code").isEqualTo("FRANCHISE_NOT_FOUND");
    }

    @Test
    void shouldCreateTheUniqueIndexesDeclaredOnTheDocuments() {
        assertUniqueIndex(FranchiseDocument.class, "uk_franchise_name_key");
        assertUniqueIndex(StoreDocument.class, "uk_store_franchise_name_key");
        assertUniqueIndex(ProductDocument.class, "uk_product_store_name_key");
    }

    @Test
    void shouldExposeOpenApiDocumentationAndHealth() {
        webTestClient.get().uri("/v3/api-docs")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.paths['/api/v1/franchises'].post.operationId").isEqualTo("createFranchise")
                .jsonPath("$.paths['/api/v1/franchises/{franchiseId}/name'].patch.operationId")
                .isEqualTo("updateFranchiseName")
                .jsonPath("$.paths['/api/v1/franchises/{franchiseId}/stores'].post.operationId").isEqualTo("addStore")
                .jsonPath("$.paths['/api/v1/franchises/{franchiseId}/stores/{storeId}/name'].patch.operationId")
                .isEqualTo("updateStoreName")
                .jsonPath("$.paths['/api/v1/franchises/{franchiseId}/stores/{storeId}/products'].post.operationId")
                .isEqualTo("addProduct")
                .jsonPath("$.paths['/api/v1/franchises/{franchiseId}/stores/{storeId}/products/{productId}'].delete.operationId")
                .isEqualTo("deleteProduct")
                .jsonPath("$.paths['/api/v1/franchises/{franchiseId}/stores/{storeId}/products/{productId}/stock'].patch.operationId")
                .isEqualTo("updateProductStock")
                .jsonPath("$.paths['/api/v1/franchises/{franchiseId}/stores/{storeId}/products/{productId}/name'].patch.operationId")
                .isEqualTo("updateProductName")
                .jsonPath("$.paths['/api/v1/franchises/{franchiseId}/stores/top-stock-products'].get.operationId")
                .isEqualTo("getTopStockProducts");

        webTestClient.get().uri("/actuator/health")
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    void shouldDocumentEveryEndpointWithRequestAndResponseExamples() {
        String franchise = "$.paths['/api/v1/franchises']";
        String franchiseName = "$.paths['/api/v1/franchises/{franchiseId}/name']";
        String stores = "$.paths['/api/v1/franchises/{franchiseId}/stores']";
        String storeName = "$.paths['/api/v1/franchises/{franchiseId}/stores/{storeId}/name']";
        String products = "$.paths['/api/v1/franchises/{franchiseId}/stores/{storeId}/products']";
        String product = "$.paths['/api/v1/franchises/{franchiseId}/stores/{storeId}/products/{productId}']";
        String productStock = "$.paths['/api/v1/franchises/{franchiseId}/stores/{storeId}/products/{productId}/stock']";
        String productName = "$.paths['/api/v1/franchises/{franchiseId}/stores/{storeId}/products/{productId}/name']";
        String topStockProducts = "$.paths['/api/v1/franchises/{franchiseId}/stores/top-stock-products']";

        webTestClient.get().uri("/v3/api-docs")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath(franchise + ".post.requestBody.content['application/json'].examples.createFranchise.value").exists()
                .jsonPath(franchise + ".post.responses['201'].content['application/json'].examples.created.value").exists()
                .jsonPath(franchiseName + ".patch.requestBody.content['application/json'].examples.renameFranchise.value").exists()
                .jsonPath(franchiseName + ".patch.responses['200'].content['application/json'].examples.renamed.value").exists()
                .jsonPath(stores + ".post.requestBody.content['application/json'].examples.addStore.value").exists()
                .jsonPath(stores + ".post.responses['201'].content['application/json'].examples.created.value").exists()
                .jsonPath(storeName + ".patch.requestBody.content['application/json'].examples.renameStore.value").exists()
                .jsonPath(storeName + ".patch.responses['200'].content['application/json'].examples.renamed.value").exists()
                .jsonPath(products + ".post.requestBody.content['application/json'].examples.addProduct.value").exists()
                .jsonPath(products + ".post.responses['201'].content['application/json'].examples.created.value").exists()
                .jsonPath(product + ".delete.responses['404'].content['application/problem+json'].examples.productNotFound.value")
                .exists()
                .jsonPath(productStock + ".patch.requestBody.content['application/json'].examples.updateStock.value").exists()
                .jsonPath(productStock + ".patch.responses['200'].content['application/json'].examples.stockUpdated.value").exists()
                .jsonPath(productName + ".patch.requestBody.content['application/json'].examples.renameProduct.value").exists()
                .jsonPath(productName + ".patch.responses['200'].content['application/json'].examples.renamed.value").exists()
                .jsonPath(topStockProducts + ".get.responses['200'].content['application/json'].examples.topStockProducts.value")
                .exists();
    }

    private WebTestClient.ResponseSpec post(String uri, Map<String, Object> body) {
        return webTestClient.post().uri(uri)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .exchange();
    }

    private WebTestClient.ResponseSpec patch(String uri, Map<String, Object> body) {
        return webTestClient.patch().uri(uri)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .exchange();
    }

    private String createFranchise(String name) {
        return createdId(post(FRANCHISES, named(name)));
    }

    private String createStore(String franchiseId, String name) {
        return createdId(post(storesOf(franchiseId), named(name)));
    }

    private String createProduct(String franchiseId, String storeId, String name) {
        return createdId(post(productsOf(franchiseId, storeId), product(name, 10)));
    }

    private static String createdId(WebTestClient.ResponseSpec response) {
        Map<?, ?> created = response
                .expectStatus().isCreated()
                .expectBody(Map.class)
                .returnResult()
                .getResponseBody();
        return String.valueOf(Objects.requireNonNull(created).get("id"));
    }

    private static Map<String, Object> named(String name) {
        return Map.of("name", name);
    }

    private static Map<String, Object> product(String name, int stock) {
        return Map.of("name", name, "stock", stock);
    }

    private static String storesOf(String franchiseId) {
        return FRANCHISES + "/" + franchiseId + "/stores";
    }

    private static String productsOf(String franchiseId, String storeId) {
        return storesOf(franchiseId) + "/" + storeId + "/products";
    }

    private static String topStockProductsOf(String franchiseId) {
        return storesOf(franchiseId) + "/top-stock-products";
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
