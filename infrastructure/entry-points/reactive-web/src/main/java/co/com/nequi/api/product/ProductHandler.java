package co.com.nequi.api.product;

import co.com.nequi.api.dto.ProductNameRequest;
import co.com.nequi.api.dto.ProductRequest;
import co.com.nequi.api.dto.ProductResponse;
import co.com.nequi.api.dto.StockRequest;
import co.com.nequi.api.dto.StoreTopProductResponse;
import co.com.nequi.api.error.ApiErrorHandler;
import co.com.nequi.api.response.ResponseFactory;
import co.com.nequi.api.validation.RequestValidator;
import co.com.nequi.usecase.product.ProductUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import static co.com.nequi.api.ApiPaths.FRANCHISE_ID;
import static co.com.nequi.api.ApiPaths.PRODUCT_ID;
import static co.com.nequi.api.ApiPaths.STORE_ID;

@Component
@RequiredArgsConstructor
public class ProductHandler {

    private final ProductUseCase productUseCase;
    private final RequestValidator requestValidator;
    private final ApiErrorHandler errorHandler;

    public Mono<ServerResponse> addProduct(ServerRequest request) {
        return Mono.zip(
                        requestValidator.pathId(request, FRANCHISE_ID),
                        requestValidator.pathId(request, STORE_ID),
                        requestValidator.body(request, ProductRequest.class))
                .flatMap(input -> productUseCase.addProduct(
                        input.getT1(), input.getT2(), input.getT3().name(), input.getT3().stock()))
                .map(ProductResponse::from)
                .flatMap(product -> ResponseFactory.created(request, product.id(), product))
                .onErrorResume(error -> errorHandler.handle(error, request));
    }

    public Mono<ServerResponse> updateProductStock(ServerRequest request) {
        return Mono.zip(
                        requestValidator.pathId(request, FRANCHISE_ID),
                        requestValidator.pathId(request, STORE_ID),
                        requestValidator.pathId(request, PRODUCT_ID),
                        requestValidator.body(request, StockRequest.class))
                .flatMap(input -> productUseCase.updateProductStock(
                        input.getT1(), input.getT2(), input.getT3(), input.getT4().stock()))
                .map(ProductResponse::from)
                .flatMap(ResponseFactory::ok)
                .onErrorResume(error -> errorHandler.handle(error, request));
    }

    public Mono<ServerResponse> updateProductName(ServerRequest request) {
        return Mono.zip(
                        requestValidator.pathId(request, FRANCHISE_ID),
                        requestValidator.pathId(request, STORE_ID),
                        requestValidator.pathId(request, PRODUCT_ID),
                        requestValidator.body(request, ProductNameRequest.class))
                .flatMap(input -> productUseCase.updateProductName(
                        input.getT1(), input.getT2(), input.getT3(), input.getT4().name()))
                .map(ProductResponse::from)
                .flatMap(ResponseFactory::ok)
                .onErrorResume(error -> errorHandler.handle(error, request));
    }

    public Mono<ServerResponse> getTopStockProducts(ServerRequest request) {
        return requestValidator.pathId(request, FRANCHISE_ID)
                .flatMap(franchiseId -> productUseCase.getTopStockProducts(franchiseId)
                        .map(StoreTopProductResponse::from)
                        .collectList())
                .flatMap(ResponseFactory::ok)
                .onErrorResume(error -> errorHandler.handle(error, request));
    }

    public Mono<ServerResponse> deleteProduct(ServerRequest request) {
        return Mono.zip(
                        requestValidator.pathId(request, FRANCHISE_ID),
                        requestValidator.pathId(request, STORE_ID),
                        requestValidator.pathId(request, PRODUCT_ID))
                .flatMap(ids -> productUseCase.deleteProduct(ids.getT1(), ids.getT2(), ids.getT3()))
                .then(ServerResponse.noContent().build())
                .onErrorResume(error -> errorHandler.handle(error, request));
    }
}
