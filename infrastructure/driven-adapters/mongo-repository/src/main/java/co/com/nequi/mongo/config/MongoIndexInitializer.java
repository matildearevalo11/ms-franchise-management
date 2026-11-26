package co.com.nequi.mongo.config;

import co.com.nequi.mongo.franchise.FranchiseDocument;
import co.com.nequi.mongo.product.ProductDocument;
import co.com.nequi.mongo.store.StoreDocument;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.index.IndexResolver;
import org.springframework.data.mongodb.core.index.MongoPersistentEntityIndexResolver;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.List;

@Slf4j
@Component
public class MongoIndexInitializer {

    private static final List<Class<?>> INDEXED_DOCUMENTS =
            List.of(FranchiseDocument.class, StoreDocument.class, ProductDocument.class);

    private final ReactiveMongoTemplate mongoTemplate;
    private final IndexResolver indexResolver;

    public MongoIndexInitializer(ReactiveMongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
        this.indexResolver = new MongoPersistentEntityIndexResolver(mongoTemplate.getConverter().getMappingContext());
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        createIndexes().subscribe(
                index -> log.info("MongoDB index {} is ready", index),
                error -> log.error("MongoDB indexes could not be created", error));
    }

    Flux<String> createIndexes() {
        return Flux.fromIterable(INDEXED_DOCUMENTS)
                .concatMap(documentType -> Flux.fromIterable(indexResolver.resolveIndexFor(documentType))
                        .concatMap(mongoTemplate.indexOps(documentType)::createIndex));
    }
}
