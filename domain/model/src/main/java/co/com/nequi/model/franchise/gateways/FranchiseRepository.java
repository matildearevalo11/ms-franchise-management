package co.com.nequi.model.franchise.gateways;

import co.com.nequi.model.franchise.Franchise;
import reactor.core.publisher.Mono;

public interface FranchiseRepository {

    Mono<Franchise> create(Franchise franchise);

    Mono<Boolean> existsById(String id);

    Mono<Boolean> existsByName(String name);
}
