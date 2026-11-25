package co.com.nequi.mongo.franchise;

import co.com.nequi.model.exception.BusinessErrorCode;
import co.com.nequi.model.exception.BusinessException;
import co.com.nequi.model.franchise.Franchise;
import co.com.nequi.model.franchise.gateways.FranchiseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.Locale;

@Repository
@RequiredArgsConstructor
public class FranchiseRepositoryAdapter implements FranchiseRepository {

    private final FranchiseMongoRepository repository;

    @Override
    public Mono<Franchise> create(Franchise franchise) {
        return repository.insert(toDocument(franchise))
                .onErrorMap(DuplicateKeyException.class,
                        duplicate -> new BusinessException(BusinessErrorCode.FRANCHISE_ALREADY_EXISTS))
                .map(FranchiseRepositoryAdapter::toEntity);
    }

    @Override
    public Mono<Boolean> existsByName(String name) {
        return repository.existsByNameKey(nameKey(name));
    }

    private static String nameKey(String name) {
        return name.toLowerCase(Locale.ROOT);
    }

    private static FranchiseDocument toDocument(Franchise franchise) {
        return new FranchiseDocument(franchise.getId(), franchise.getName(), nameKey(franchise.getName()));
    }

    private static Franchise toEntity(FranchiseDocument document) {
        return Franchise.builder()
                .id(document.id())
                .name(document.name())
                .build();
    }
}
