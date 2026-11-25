package co.com.nequi.mongo.franchise;

import co.com.nequi.model.exception.BusinessErrorCode;
import co.com.nequi.model.exception.BusinessException;
import co.com.nequi.model.franchise.Franchise;
import co.com.nequi.model.franchise.gateways.FranchiseRepository;
import co.com.nequi.mongo.common.NameKey;
import co.com.nequi.mongo.helper.AdapterOperations;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public class FranchiseRepositoryAdapter
        extends AdapterOperations<Franchise, FranchiseDocument, String, FranchiseMongoRepository>
        implements FranchiseRepository {

    public FranchiseRepositoryAdapter(FranchiseMongoRepository repository, ObjectMapper mapper) {
        super(repository, mapper, document -> mapper.mapBuilder(document, Franchise.FranchiseBuilder.class).build());
    }

    @Override
    public Mono<Franchise> create(Franchise franchise) {
        return repository.insert(toDocument(franchise))
                .onErrorMap(DuplicateKeyException.class,
                        duplicate -> new BusinessException(BusinessErrorCode.FRANCHISE_ALREADY_EXISTS))
                .map(this::toEntity);
    }

    @Override
    public Mono<Boolean> existsById(String id) {
        return repository.existsById(id);
    }

    @Override
    public Mono<Boolean> existsByName(String name) {
        return repository.existsByNameKey(NameKey.of(name));
    }

    private FranchiseDocument toDocument(Franchise franchise) {
        FranchiseDocument document = toData(franchise);
        document.setNameKey(NameKey.of(franchise.getName()));
        return document;
    }
}
