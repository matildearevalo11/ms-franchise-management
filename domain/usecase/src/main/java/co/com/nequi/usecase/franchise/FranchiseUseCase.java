package co.com.nequi.usecase.franchise;

import co.com.nequi.model.franchise.Franchise;
import co.com.nequi.model.franchise.gateways.FranchiseRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import static co.com.nequi.model.exception.BusinessErrorCode.FRANCHISE_ALREADY_EXISTS;
import static co.com.nequi.model.exception.BusinessErrorCode.FRANCHISE_NOT_FOUND;
import static co.com.nequi.usecase.rule.BusinessRules.forbid;
import static co.com.nequi.usecase.rule.BusinessRules.require;

@RequiredArgsConstructor
public class FranchiseUseCase {

    private final FranchiseRepository franchiseRepository;

    public Mono<Franchise> createFranchise(String name) {
        return Mono.just(name)
                .map(String::trim)
                .flatMap(trimmedName -> forbid(() -> franchiseRepository.existsByName(trimmedName), FRANCHISE_ALREADY_EXISTS)
                        .then(Mono.fromSupplier(() -> Franchise.builder().name(trimmedName).build())))
                .flatMap(franchiseRepository::create);
    }

    public Mono<Franchise> updateFranchiseName(String franchiseId, String name) {
        return Mono.just(name)
                .map(String::trim)
                .flatMap(trimmedName -> require(() -> franchiseRepository.existsById(franchiseId), FRANCHISE_NOT_FOUND)
                        .then(forbid(() -> franchiseRepository.existsByNameAndIdNot(trimmedName, franchiseId),
                                FRANCHISE_ALREADY_EXISTS))
                        .then(Mono.fromSupplier(() -> Franchise.builder().id(franchiseId).name(trimmedName).build())))
                .flatMap(franchiseRepository::update);
    }
}
