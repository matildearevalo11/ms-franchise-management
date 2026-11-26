package co.com.nequi.api.product;

import co.com.nequi.api.dto.ProductRequest;
import co.com.nequi.api.dto.ProductResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static co.com.nequi.api.ApiPaths.FRANCHISE_ID;
import static co.com.nequi.api.ApiPaths.PRODUCTS;
import static co.com.nequi.api.ApiPaths.STORE_ID;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.MediaType.APPLICATION_PROBLEM_JSON_VALUE;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class ProductRouter {

    @Bean
    @RouterOperation(path = PRODUCTS, method = RequestMethod.POST,
            beanClass = ProductHandler.class, beanMethod = "addProduct",
            operation = @Operation(operationId = "addProduct", summary = "Add a product to a store", tags = "Products",
                    parameters = {
                            @Parameter(in = ParameterIn.PATH, name = FRANCHISE_ID, required = true,
                                    description = "Franchise identifier (ObjectId)",
                                    example = "6745f1c2e4b0a1b2c3d4e5f6"),
                            @Parameter(in = ParameterIn.PATH, name = STORE_ID, required = true,
                                    description = "Store identifier (ObjectId)",
                                    example = "6745f1c2e4b0a1b2c3d4e5f7")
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
                                                    value = ProductApiExamples.NOT_FOUND))),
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
                    }))
    public RouterFunction<ServerResponse> productRoutes(ProductHandler productHandler) {
        return route(POST(PRODUCTS), productHandler::addProduct);
    }
}
