package co.com.nequi.usecase.store;

import co.com.nequi.model.franchise.gateways.FranchiseRepository;
import co.com.nequi.model.store.Store;
import co.com.nequi.model.store.gateways.StoreRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import static co.com.nequi.model.exception.BusinessErrorCode.FRANCHISE_NOT_FOUND;
import static co.com.nequi.model.exception.BusinessErrorCode.STORE_ALREADY_EXISTS;
import static co.com.nequi.model.exception.BusinessErrorCode.STORE_NOT_FOUND;
import static co.com.nequi.usecase.rule.BusinessRules.forbid;
import static co.com.nequi.usecase.rule.BusinessRules.require;

@RequiredArgsConstructor
public class StoreUseCase {

    private final StoreRepository storeRepository;
    private final FranchiseRepository franchiseRepository;

    public Mono<Store> addStore(String franchiseId, String name) {
        return Mono.just(name)
                .map(String::trim)
                .flatMap(trimmedName -> require(() -> franchiseRepository.existsById(franchiseId), FRANCHISE_NOT_FOUND)
                        .then(forbid(() -> storeRepository.existsByNameAndFranchiseId(trimmedName, franchiseId),
                                STORE_ALREADY_EXISTS))
                        .then(Mono.fromSupplier(() -> Store.builder()
                                .name(trimmedName)
                                .franchiseId(franchiseId)
                                .build())))
                .flatMap(storeRepository::create);
    }

    public Mono<Store> updateStoreName(String franchiseId, String storeId, String name) {
        return Mono.just(name)
                .map(String::trim)
                .flatMap(trimmedName -> require(() -> franchiseRepository.existsById(franchiseId), FRANCHISE_NOT_FOUND)
                        .then(require(() -> storeRepository.existsByIdAndFranchiseId(storeId, franchiseId), STORE_NOT_FOUND))
                        .then(forbid(() -> storeRepository.existsByNameAndFranchiseIdAndIdNot(trimmedName, franchiseId, storeId),
                                STORE_ALREADY_EXISTS))
                        .then(Mono.fromSupplier(() -> Store.builder()
                                .id(storeId)
                                .name(trimmedName)
                                .franchiseId(franchiseId)
                                .build())))
                .flatMap(storeRepository::update);
    }
}
