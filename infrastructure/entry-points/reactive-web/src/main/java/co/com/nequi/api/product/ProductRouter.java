package co.com.nequi.api.product;

import co.com.nequi.api.dto.ProductNameRequest;
import co.com.nequi.api.dto.ProductRequest;
import co.com.nequi.api.dto.ProductResponse;
import co.com.nequi.api.dto.StockRequest;
import co.com.nequi.api.dto.StoreTopProductResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static co.com.nequi.api.ApiPaths.FRANCHISE_ID;
import static co.com.nequi.api.ApiPaths.PRODUCT;
import static co.com.nequi.api.ApiPaths.PRODUCTS;
import static co.com.nequi.api.ApiPaths.PRODUCT_ID;
import static co.com.nequi.api.ApiPaths.PRODUCT_NAME;
import static co.com.nequi.api.ApiPaths.PRODUCT_STOCK;
import static co.com.nequi.api.ApiPaths.STORE_ID;
import static co.com.nequi.api.ApiPaths.TOP_STOCK_PRODUCTS;
import static co.com.nequi.api.product.ProductApiExamples.FRANCHISE_ID_EXAMPLE;
import static co.com.nequi.api.product.ProductApiExamples.PRODUCT_ID_EXAMPLE;
import static co.com.nequi.api.product.ProductApiExamples.STORE_ID_EXAMPLE;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.MediaType.APPLICATION_PROBLEM_JSON_VALUE;
import static org.springframework.web.reactive.function.server.RequestPredicates.DELETE;
import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.PATCH;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class ProductRouter {

    @Bean
    @RouterOperations({
            @RouterOperation(path = PRODUCTS, method = RequestMethod.POST,
                    beanClass = ProductHandler.class, beanMethod = "addProduct",
                    operation = @Operation(operationId = "addProduct", summary = "Add a product to a store", tags = "Products",
                            parameters = {
                                    @Parameter(in = ParameterIn.PATH, name = FRANCHISE_ID, required = true,
                                            description = "Franchise identifier (ObjectId)", example = FRANCHISE_ID_EXAMPLE),
                                    @Parameter(in = ParameterIn.PATH, name = STORE_ID, required = true,
                                            description = "Store identifier (ObjectId)", example = STORE_ID_EXAMPLE)
                            },
                            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ProductRequest.class),
                                    examples = @ExampleObject(name = "addProduct", value = ProductApiExamples.ADD_REQUEST))),
                            responses = {
                                    @ApiResponse(responseCode = "201", description = "Product created",
                                            content = @Content(mediaType = APPLICATION_JSON_VALUE,
                                                    schema = @Schema(implementation = ProductResponse.class),
                                                    examples = @ExampleObject(name = "created",
                                                            value = ProductApiExamples.CREATED))),
                                    @ApiResponse(responseCode = "400", description = "Invalid identifiers or request body",
                                            content = @Content(mediaType = APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class),
                                                    examples = @ExampleObject(name = "invalidRequest",
                                                            value = ProductApiExamples.INVALID_REQUEST))),
                                    @ApiResponse(responseCode = "404", description = "Franchise not found, or store not found in the franchise",
                                            content = @Content(mediaType = APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class),
                                                    examples = @ExampleObject(name = "storeNotFound",
                                                            value = ProductApiExamples.STORE_NOT_FOUND))),
                                    @ApiResponse(responseCode = "409", description = "The store already has a product with that name",
                                            content = @Content(mediaType = APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class),
                                                    examples = @ExampleObject(name = "alreadyExists",
                                                            value = ProductApiExamples.ALREADY_EXISTS))),
                                    @ApiResponse(responseCode = "415", description = "Content-Type is not application/json",
                                            content = @Content(mediaType = APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class),
                                                    examples = @ExampleObject(name = "unsupportedMediaType",
                                                            value = ProductApiExamples.UNSUPPORTED_MEDIA_TYPE)))
                            })),
            @RouterOperation(path = PRODUCT, method = RequestMethod.DELETE,
                    beanClass = ProductHandler.class, beanMethod = "deleteProduct",
                    operation = @Operation(operationId = "deleteProduct", summary = "Delete a product from a store", tags = "Products",
                            parameters = {
                                    @Parameter(in = ParameterIn.PATH, name = FRANCHISE_ID, required = true,
                                            description = "Franchise identifier (ObjectId)", example = FRANCHISE_ID_EXAMPLE),
                                    @Parameter(in = ParameterIn.PATH, name = STORE_ID, required = true,
                                            description = "Store identifier (ObjectId)", example = STORE_ID_EXAMPLE),
                                    @Parameter(in = ParameterIn.PATH, name = PRODUCT_ID, required = true,
                                            description = "Product identifier (ObjectId)", example = PRODUCT_ID_EXAMPLE)
                            },
                            responses = {
                                    @ApiResponse(responseCode = "204", description = "Product deleted"),
                                    @ApiResponse(responseCode = "400", description = "Invalid identifiers",
                                            content = @Content(mediaType = APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class),
                                                    examples = @ExampleObject(name = "invalidProductId",
                                                            value = ProductApiExamples.INVALID_PRODUCT_ID))),
                                    @ApiResponse(responseCode = "404",
                                            description = "Franchise not found, store not found in the franchise, or product not found in the store",
                                            content = @Content(mediaType = APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class),
                                                    examples = @ExampleObject(name = "productNotFound",
                                                            value = ProductApiExamples.PRODUCT_NOT_FOUND)))
                            })),
            @RouterOperation(path = PRODUCT_STOCK, method = RequestMethod.PATCH,
                    beanClass = ProductHandler.class, beanMethod = "updateProductStock",
                    operation = @Operation(operationId = "updateProductStock", summary = "Replace the stock of a product",
                            tags = "Products",
                            parameters = {
                                    @Parameter(in = ParameterIn.PATH, name = FRANCHISE_ID, required = true,
                                            description = "Franchise identifier (ObjectId)", example = FRANCHISE_ID_EXAMPLE),
                                    @Parameter(in = ParameterIn.PATH, name = STORE_ID, required = true,
                                            description = "Store identifier (ObjectId)", example = STORE_ID_EXAMPLE),
                                    @Parameter(in = ParameterIn.PATH, name = PRODUCT_ID, required = true,
                                            description = "Product identifier (ObjectId)", example = PRODUCT_ID_EXAMPLE)
                            },
                            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = StockRequest.class),
                                    examples = @ExampleObject(name = "updateStock", value = ProductApiExamples.STOCK_REQUEST))),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Stock updated",
                                            content = @Content(mediaType = APPLICATION_JSON_VALUE,
                                                    schema = @Schema(implementation = ProductResponse.class),
                                                    examples = @ExampleObject(name = "stockUpdated",
                                                            value = ProductApiExamples.STOCK_UPDATED))),
                                    @ApiResponse(responseCode = "400", description = "Invalid identifiers or request body",
                                            content = @Content(mediaType = APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class),
                                                    examples = @ExampleObject(name = "invalidStock",
                                                            value = ProductApiExamples.INVALID_STOCK))),
                                    @ApiResponse(responseCode = "404",
                                            description = "Franchise not found, store not found in the franchise, or product not found in the store",
                                            content = @Content(mediaType = APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class),
                                                    examples = @ExampleObject(name = "productNotFound",
                                                            value = ProductApiExamples.STOCK_PRODUCT_NOT_FOUND))),
                                    @ApiResponse(responseCode = "415", description = "Content-Type is not application/json",
                                            content = @Content(mediaType = APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class),
                                                    examples = @ExampleObject(name = "unsupportedMediaType",
                                                            value = ProductApiExamples.STOCK_UNSUPPORTED_MEDIA_TYPE)))
                            })),
            @RouterOperation(path = PRODUCT_NAME, method = RequestMethod.PATCH,
                    beanClass = ProductHandler.class, beanMethod = "updateProductName",
                    operation = @Operation(operationId = "updateProductName", summary = "Rename a product of a store",
                            tags = "Products",
                            parameters = {
                                    @Parameter(in = ParameterIn.PATH, name = FRANCHISE_ID, required = true,
                                            description = "Franchise identifier (ObjectId)", example = FRANCHISE_ID_EXAMPLE),
                                    @Parameter(in = ParameterIn.PATH, name = STORE_ID, required = true,
                                            description = "Store identifier (ObjectId)", example = STORE_ID_EXAMPLE),
                                    @Parameter(in = ParameterIn.PATH, name = PRODUCT_ID, required = true,
                                            description = "Product identifier (ObjectId)", example = PRODUCT_ID_EXAMPLE)
                            },
                            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ProductNameRequest.class),
                                    examples = @ExampleObject(name = "renameProduct", value = ProductApiExamples.RENAME_REQUEST))),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Product renamed",
                                            content = @Content(mediaType = APPLICATION_JSON_VALUE,
                                                    schema = @Schema(implementation = ProductResponse.class),
                                                    examples = @ExampleObject(name = "renamed",
                                                            value = ProductApiExamples.RENAMED))),
                                    @ApiResponse(responseCode = "400", description = "Invalid identifiers or request body",
                                            content = @Content(mediaType = APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class),
                                                    examples = @ExampleObject(name = "invalidRename",
                                                            value = ProductApiExamples.INVALID_RENAME))),
                                    @ApiResponse(responseCode = "404",
                                            description = "Franchise not found, store not found in the franchise, or product not found in the store",
                                            content = @Content(mediaType = APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class),
                                                    examples = @ExampleObject(name = "productNotFound",
                                                            value = ProductApiExamples.RENAME_PRODUCT_NOT_FOUND))),
                                    @ApiResponse(responseCode = "409", description = "Another product of the store already has that name",
                                            content = @Content(mediaType = APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class),
                                                    examples = @ExampleObject(name = "nameTaken",
                                                            value = ProductApiExamples.NAME_TAKEN))),
                                    @ApiResponse(responseCode = "415", description = "Content-Type is not application/json",
                                            content = @Content(mediaType = APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class),
                                                    examples = @ExampleObject(name = "unsupportedMediaType",
                                                            value = ProductApiExamples.RENAME_UNSUPPORTED_MEDIA_TYPE)))
                            })),
            @RouterOperation(path = TOP_STOCK_PRODUCTS, method = RequestMethod.GET,
                    beanClass = ProductHandler.class, beanMethod = "getTopStockProducts",
                    operation = @Operation(operationId = "getTopStockProducts",
                            summary = "Get the product with the most stock of each store of a franchise", tags = "Products",
                            description = "Stores without products are left out. Ties are broken by product name (case insensitive) "
                                    + "and the list is sorted by store name (case insensitive).",
                            parameters = @Parameter(in = ParameterIn.PATH, name = FRANCHISE_ID, required = true,
                                    description = "Franchise identifier (ObjectId)", example = FRANCHISE_ID_EXAMPLE),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Top stock product of each store",
                                            content = @Content(mediaType = APPLICATION_JSON_VALUE,
                                                    array = @ArraySchema(schema = @Schema(implementation = StoreTopProductResponse.class)),
                                                    examples = @ExampleObject(name = "topStockProducts",
                                                            value = ProductApiExamples.TOP_STOCK_PRODUCTS))),
                                    @ApiResponse(responseCode = "400", description = "Invalid franchise id",
                                            content = @Content(mediaType = APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class),
                                                    examples = @ExampleObject(name = "invalidFranchiseId",
                                                            value = ProductApiExamples.INVALID_FRANCHISE_ID))),
                                    @ApiResponse(responseCode = "404", description = "Franchise not found",
                                            content = @Content(mediaType = APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class),
                                                    examples = @ExampleObject(name = "franchiseNotFound",
                                                            value = ProductApiExamples.FRANCHISE_NOT_FOUND)))
                            }))
    })
    public RouterFunction<ServerResponse> productRoutes(ProductHandler productHandler) {
        return route(POST(PRODUCTS), productHandler::addProduct)
                .andRoute(DELETE(PRODUCT), productHandler::deleteProduct)
                .andRoute(PATCH(PRODUCT_STOCK), productHandler::updateProductStock)
                .andRoute(PATCH(PRODUCT_NAME), productHandler::updateProductName)
                .andRoute(GET(TOP_STOCK_PRODUCTS), productHandler::getTopStockProducts);
    }
}
