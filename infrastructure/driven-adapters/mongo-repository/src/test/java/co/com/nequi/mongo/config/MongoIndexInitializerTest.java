package co.com.nequi.mongo.config;

import co.com.nequi.mongo.franchise.FranchiseDocument;
import co.com.nequi.mongo.store.StoreDocument;
import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import org.springframework.data.mongodb.core.convert.MongoConverter;
import org.springframework.data.mongodb.core.index.IndexDefinition;
import org.springframework.data.mongodb.core.index.ReactiveIndexOperations;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MongoIndexInitializerTest {

    @Mock
    private ReactiveMongoTemplate mongoTemplate;

    @Mock
    private MongoConverter converter;

    @Mock
    private ReactiveIndexOperations franchiseIndexes;

    @Mock
    private ReactiveIndexOperations storeIndexes;

    private MongoIndexInitializer initializer;

    @BeforeEach
    void setUp() {
        when(mongoTemplate.getConverter()).thenReturn(converter);
        doReturn(new MongoMappingContext()).when(converter).getMappingContext();
        when(mongoTemplate.indexOps(FranchiseDocument.class)).thenReturn(franchiseIndexes);
        lenient().when(mongoTemplate.indexOps(StoreDocument.class)).thenReturn(storeIndexes);
        initializer = new MongoIndexInitializer(mongoTemplate);
    }

    @Test
    void shouldCreateTheIndexesDeclaredOnEveryDocument() {
        when(franchiseIndexes.createIndex(any(IndexDefinition.class))).thenReturn(Mono.just("uk_franchise_name_key"));
        when(storeIndexes.createIndex(any(IndexDefinition.class))).thenReturn(Mono.just("uk_store_franchise_name_key"));

        StepVerifier.create(initializer.createIndexes())
                .expectNext("uk_franchise_name_key", "uk_store_franchise_name_key")
                .verifyComplete();

        assertUniqueIndex(franchiseIndexes, "uk_franchise_name_key", new Document("nameKey", 1));
        assertUniqueIndex(storeIndexes, "uk_store_franchise_name_key",
                new Document("franchiseId", 1).append("nameKey", 1));
    }

    @Test
    void shouldCreateIndexesWhenApplicationIsReady() {
        when(franchiseIndexes.createIndex(any(IndexDefinition.class))).thenReturn(Mono.just("uk_franchise_name_key"));
        when(storeIndexes.createIndex(any(IndexDefinition.class))).thenReturn(Mono.just("uk_store_franchise_name_key"));

        initializer.onApplicationReady();

        verify(storeIndexes, timeout(1000)).createIndex(any(IndexDefinition.class));
    }

    @Test
    void shouldKeepTheApplicationRunningWhenIndexCreationFails() {
        when(franchiseIndexes.createIndex(any(IndexDefinition.class)))
                .thenReturn(Mono.error(new IllegalStateException("not primary")));

        initializer.onApplicationReady();

        verify(franchiseIndexes, timeout(1000)).createIndex(any(IndexDefinition.class));
    }

    private static void assertUniqueIndex(ReactiveIndexOperations operations, String name, Document keys) {
        ArgumentCaptor<IndexDefinition> index = ArgumentCaptor.forClass(IndexDefinition.class);
        verify(operations).createIndex(index.capture());
        assertThat(index.getValue().getIndexKeys()).isEqualTo(keys);
        assertThat(index.getValue().getIndexOptions().getBoolean("unique")).isTrue();
        assertThat(index.getValue().getIndexOptions().getString("name")).isEqualTo(name);
    }
}
