package co.com.nequi.usecase.franchise;

import co.com.nequi.model.exception.BusinessErrorCode;
import co.com.nequi.model.exception.BusinessException;
import co.com.nequi.model.franchise.Franchise;
import co.com.nequi.model.franchise.gateways.FranchiseRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RequiredArgsConstructor
public class FranchiseUseCase {

    private final FranchiseRepository franchiseRepository;

    public Mono<Franchise> createFranchise(String name) {
        return Mono.just(name)
                .map(String::trim)
                .flatMap(trimmedName -> franchiseRepository.existsByName(trimmedName)
                        .filter(Boolean.FALSE::equals)
                        .switchIfEmpty(Mono.error(() -> new BusinessException(BusinessErrorCode.FRANCHISE_ALREADY_EXISTS)))
                        .map(available -> Franchise.builder()
                                .id(UUID.randomUUID().toString())
                                .name(trimmedName)
                                .build()))
                .flatMap(franchiseRepository::create);
    }
}
