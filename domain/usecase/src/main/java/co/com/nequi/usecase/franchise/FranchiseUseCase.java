package co.com.nequi.usecase.franchise;

import co.com.nequi.model.franchise.Franchise;
import co.com.nequi.model.franchise.gateways.FranchiseRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.util.UUID;

import static co.com.nequi.model.exception.BusinessErrorCode.FRANCHISE_ALREADY_EXISTS;
import static co.com.nequi.usecase.rule.BusinessRules.forbid;

@RequiredArgsConstructor
public class FranchiseUseCase {

    private final FranchiseRepository franchiseRepository;

    public Mono<Franchise> createFranchise(String name) {
        return Mono.just(name)
                .map(String::trim)
                .flatMap(trimmedName -> forbid(() -> franchiseRepository.existsByName(trimmedName), FRANCHISE_ALREADY_EXISTS)
                        .then(Mono.fromSupplier(() -> newFranchise(trimmedName))))
                .flatMap(franchiseRepository::create);
    }

    private static Franchise newFranchise(String name) {
        return Franchise.builder()
                .id(UUID.randomUUID().toString())
                .name(name)
                .build();
    }
}
