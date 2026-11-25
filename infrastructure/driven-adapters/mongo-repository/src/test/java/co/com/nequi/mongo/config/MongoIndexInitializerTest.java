package co.com.nequi.mongo.config;

import co.com.nequi.mongo.franchise.FranchiseDocument;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.convert.MongoConverter;
import org.springframework.data.mongodb.core.index.IndexDefinition;
import org.springframework.data.mongodb.core.index.ReactiveIndexOperations;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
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
    private ReactiveIndexOperations indexOperations;

    private MongoIndexInitializer initializer;

    @BeforeEach
    void setUp() {
        when(mongoTemplate.getConverter()).thenReturn(converter);
        doReturn(new MongoMappingContext()).when(converter).getMappingContext();
        when(mongoTemplate.indexOps(FranchiseDocument.class)).thenReturn(indexOperations);
        initializer = new MongoIndexInitializer(mongoTemplate);
    }

    @Test
    void shouldCreateTheIndexDeclaredOnFranchiseDocument() {
        when(indexOperations.createIndex(any(IndexDefinition.class))).thenReturn(Mono.just("uk_franchise_name_key"));

        StepVerifier.create(initializer.createIndexes())
                .expectNext("uk_franchise_name_key")
                .verifyComplete();

        ArgumentCaptor<IndexDefinition> index = ArgumentCaptor.forClass(IndexDefinition.class);
        verify(indexOperations).createIndex(index.capture());
        assertThat(index.getValue().getIndexKeys().keySet()).containsExactly("nameKey");
        assertThat(index.getValue().getIndexOptions().getBoolean("unique")).isTrue();
        assertThat(index.getValue().getIndexOptions().getString("name")).isEqualTo("uk_franchise_name_key");
    }

    @Test
    void shouldCreateIndexesWhenApplicationIsReady() {
        when(indexOperations.createIndex(any(IndexDefinition.class))).thenReturn(Mono.just("uk_franchise_name_key"));

        initializer.onApplicationReady();

        verify(indexOperations, timeout(1000)).createIndex(any(IndexDefinition.class));
    }

    @Test
    void shouldKeepTheApplicationRunningWhenIndexCreationFails() {
        when(indexOperations.createIndex(any(IndexDefinition.class)))
                .thenReturn(Mono.error(new IllegalStateException("not primary")));

        initializer.onApplicationReady();

        verify(indexOperations, timeout(1000)).createIndex(any(IndexDefinition.class));
    }
}
