package co.com.nequi.api.store;

import co.com.nequi.api.ApiPaths;
import co.com.nequi.api.dto.StoreRequest;
import co.com.nequi.api.dto.StoreResponse;
import co.com.nequi.api.error.ApiErrorHandler;
import co.com.nequi.api.response.ResponseFactory;
import co.com.nequi.api.validation.RequestValidator;
import co.com.nequi.usecase.store.StoreUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class StoreHandler {

    private final StoreUseCase storeUseCase;
    private final RequestValidator requestValidator;
    private final ApiErrorHandler errorHandler;

    public Mono<ServerResponse> addStore(ServerRequest request) {
        return Mono.zip(
                        requestValidator.pathId(request, ApiPaths.FRANCHISE_ID),
                        requestValidator.body(request, StoreRequest.class))
                .flatMap(input -> storeUseCase.addStore(input.getT1(), input.getT2().name()))
                .map(StoreResponse::from)
                .flatMap(store -> ResponseFactory.created(request, store.id(), store))
                .onErrorResume(error -> errorHandler.handle(error, request));
    }
}
