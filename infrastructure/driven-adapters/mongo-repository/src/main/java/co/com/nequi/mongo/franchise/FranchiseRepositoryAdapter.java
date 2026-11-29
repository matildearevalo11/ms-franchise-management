package co.com.nequi.mongo.franchise;

import co.com.nequi.model.franchise.Franchise;
import co.com.nequi.model.franchise.gateways.FranchiseRepository;
import co.com.nequi.mongo.common.DuplicateKeyTranslator;
import co.com.nequi.mongo.common.NameKey;
import co.com.nequi.mongo.helper.AdapterOperations;
import co.com.nequi.mongo.resilience.MongoResilience;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import static co.com.nequi.model.exception.BusinessErrorCode.FRANCHISE_ALREADY_EXISTS;

@Repository
public class FranchiseRepositoryAdapter
        extends AdapterOperations<Franchise, FranchiseDocument, String, FranchiseMongoRepository>
        implements FranchiseRepository {

    private final MongoResilience resilience;

    public FranchiseRepositoryAdapter(FranchiseMongoRepository repository, ObjectMapper mapper, MongoResilience resilience) {
        super(repository, mapper, document -> mapper.mapBuilder(document, Franchise.FranchiseBuilder.class).build());
        this.resilience = resilience;
    }

    @Override
    public Mono<Franchise> create(Franchise franchise) {
        return resilience.withoutRetry(repository.insert(toDocument(franchise))
                .transform(DuplicateKeyTranslator.toBusinessError(FRANCHISE_ALREADY_EXISTS)))
                .map(this::toEntity);
    }

    @Override
    public Mono<Franchise> update(Franchise franchise) {
        return resilience.withRetry(repository.save(toDocument(franchise))
                .transform(DuplicateKeyTranslator.toBusinessError(FRANCHISE_ALREADY_EXISTS)))
                .map(this::toEntity);
    }

    @Override
    public Mono<Boolean> existsById(String id) {
        return resilience.withRetry(repository.existsById(id));
    }

    @Override
    public Mono<Boolean> existsByName(String name) {
        return resilience.withRetry(repository.existsByNameKey(NameKey.of(name)));
    }

    @Override
    public Mono<Boolean> existsByNameAndIdNot(String name, String id) {
        return resilience.withRetry(repository.existsByNameKeyAndIdNot(NameKey.of(name), id));
    }

    private FranchiseDocument toDocument(Franchise franchise) {
        FranchiseDocument document = toData(franchise);
        document.setNameKey(NameKey.of(franchise.getName()));
        return document;
    }
}
