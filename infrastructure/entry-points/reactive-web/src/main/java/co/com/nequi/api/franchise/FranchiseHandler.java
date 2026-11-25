package co.com.nequi.api.franchise;

import co.com.nequi.api.dto.FranchiseResponse;
import co.com.nequi.api.dto.NameRequest;
import co.com.nequi.api.error.ApiErrorHandler;
import co.com.nequi.api.validation.RequestValidator;
import co.com.nequi.usecase.franchise.FranchiseUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class FranchiseHandler {

    private final FranchiseUseCase franchiseUseCase;
    private final RequestValidator requestValidator;
    private final ApiErrorHandler errorHandler;

    public Mono<ServerResponse> createFranchise(ServerRequest request) {
        return requestValidator.body(request, NameRequest.class)
                .flatMap(body -> franchiseUseCase.createFranchise(body.name()))
                .map(FranchiseResponse::from)
                .flatMap(franchise -> ServerResponse
                        .created(request.uriBuilder().path("/{id}").build(franchise.id()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(franchise))
                .onErrorResume(error -> errorHandler.handle(error, request));
    }
}
