package co.com.nequi.api.franchise;

import co.com.nequi.api.dto.FranchiseRequest;
import co.com.nequi.api.dto.FranchiseResponse;
import co.com.nequi.api.error.ApiErrorHandler;
import co.com.nequi.api.response.ResponseFactory;
import co.com.nequi.api.validation.RequestValidator;
import co.com.nequi.usecase.franchise.FranchiseUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import static co.com.nequi.api.ApiPaths.FRANCHISE_ID;

@Component
@RequiredArgsConstructor
public class FranchiseHandler {

    private final FranchiseUseCase franchiseUseCase;
    private final RequestValidator requestValidator;
    private final ApiErrorHandler errorHandler;

    public Mono<ServerResponse> createFranchise(ServerRequest request) {
        return requestValidator.body(request, FranchiseRequest.class)
                .flatMap(body -> franchiseUseCase.createFranchise(body.name()))
                .map(FranchiseResponse::from)
                .flatMap(franchise -> ResponseFactory.created(request, franchise.id(), franchise))
                .onErrorResume(error -> errorHandler.handle(error, request));
    }

    public Mono<ServerResponse> updateFranchiseName(ServerRequest request) {
        return Mono.zip(
                        requestValidator.pathId(request, FRANCHISE_ID),
                        requestValidator.body(request, FranchiseRequest.class))
                .flatMap(input -> franchiseUseCase.updateFranchiseName(input.getT1(), input.getT2().name()))
                .map(FranchiseResponse::from)
                .flatMap(ResponseFactory::ok)
                .onErrorResume(error -> errorHandler.handle(error, request));
    }
}
