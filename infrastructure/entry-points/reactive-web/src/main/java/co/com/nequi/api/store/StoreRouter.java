package co.com.nequi.api.store;

import co.com.nequi.api.dto.StoreRequest;
import co.com.nequi.api.dto.StoreResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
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
import static co.com.nequi.api.ApiPaths.STORES;
import static co.com.nequi.api.ApiPaths.STORE_ID;
import static co.com.nequi.api.ApiPaths.STORE_NAME;
import static co.com.nequi.api.store.StoreApiExamples.FRANCHISE_ID_EXAMPLE;
import static co.com.nequi.api.store.StoreApiExamples.STORE_ID_EXAMPLE;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.MediaType.APPLICATION_PROBLEM_JSON_VALUE;
import static org.springframework.web.reactive.function.server.RequestPredicates.PATCH;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class StoreRouter {

    @Bean
    @RouterOperations({
            @RouterOperation(path = STORES, method = RequestMethod.POST,
                    beanClass = StoreHandler.class, beanMethod = "addStore",
                    operation = @Operation(operationId = "addStore", summary = "Add a store to a franchise", tags = "Stores",
                            parameters = @Parameter(in = ParameterIn.PATH, name = FRANCHISE_ID, required = true,
                                    description = "Franchise identifier (ObjectId)", example = FRANCHISE_ID_EXAMPLE),
                            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = StoreRequest.class),
                                    examples = @ExampleObject(name = "addStore", value = StoreApiExamples.ADD_REQUEST))),
                            responses = {
                                    @ApiResponse(responseCode = "201", description = "Store created",
                                            content = @Content(mediaType = APPLICATION_JSON_VALUE,
                                                    schema = @Schema(implementation = StoreResponse.class),
                                                    examples = @ExampleObject(name = "created",
                                                            value = StoreApiExamples.CREATED))),
                                    @ApiResponse(responseCode = "400", description = "Invalid franchise id or request body",
                                            content = @Content(mediaType = APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class),
                                                    examples = @ExampleObject(name = "invalidRequest",
                                                            value = StoreApiExamples.INVALID_REQUEST))),
                                    @ApiResponse(responseCode = "404", description = "Franchise not found",
                                            content = @Content(mediaType = APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class),
                                                    examples = @ExampleObject(name = "franchiseNotFound",
                                                            value = StoreApiExamples.FRANCHISE_NOT_FOUND))),
                                    @ApiResponse(responseCode = "409", description = "The franchise already has a store with that name",
                                            content = @Content(mediaType = APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class),
                                                    examples = @ExampleObject(name = "alreadyExists",
                                                            value = StoreApiExamples.ALREADY_EXISTS))),
                                    @ApiResponse(responseCode = "415", description = "Content-Type is not application/json",
                                            content = @Content(mediaType = APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class),
                                                    examples = @ExampleObject(name = "unsupportedMediaType",
                                                            value = StoreApiExamples.UNSUPPORTED_MEDIA_TYPE)))
                            })),
            @RouterOperation(path = STORE_NAME, method = RequestMethod.PATCH,
                    beanClass = StoreHandler.class, beanMethod = "updateStoreName",
                    operation = @Operation(operationId = "updateStoreName", summary = "Rename a store of a franchise",
                            tags = "Stores",
                            parameters = {
                                    @Parameter(in = ParameterIn.PATH, name = FRANCHISE_ID, required = true,
                                            description = "Franchise identifier (ObjectId)", example = FRANCHISE_ID_EXAMPLE),
                                    @Parameter(in = ParameterIn.PATH, name = STORE_ID, required = true,
                                            description = "Store identifier (ObjectId)", example = STORE_ID_EXAMPLE)
                            },
                            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = StoreRequest.class),
                                    examples = @ExampleObject(name = "renameStore", value = StoreApiExamples.RENAME_REQUEST))),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Store renamed",
                                            content = @Content(mediaType = APPLICATION_JSON_VALUE,
                                                    schema = @Schema(implementation = StoreResponse.class),
                                                    examples = @ExampleObject(name = "renamed",
                                                            value = StoreApiExamples.RENAMED))),
                                    @ApiResponse(responseCode = "400", description = "Invalid identifiers or request body",
                                            content = @Content(mediaType = APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class),
                                                    examples = @ExampleObject(name = "invalidRename",
                                                            value = StoreApiExamples.INVALID_RENAME))),
                                    @ApiResponse(responseCode = "404", description = "Franchise not found, or store not found in the franchise",
                                            content = @Content(mediaType = APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class),
                                                    examples = @ExampleObject(name = "storeNotFound",
                                                            value = StoreApiExamples.STORE_NOT_FOUND))),
                                    @ApiResponse(responseCode = "409", description = "Another store of the franchise already has that name",
                                            content = @Content(mediaType = APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class),
                                                    examples = @ExampleObject(name = "nameTaken",
                                                            value = StoreApiExamples.NAME_TAKEN))),
                                    @ApiResponse(responseCode = "415", description = "Content-Type is not application/json",
                                            content = @Content(mediaType = APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class),
                                                    examples = @ExampleObject(name = "unsupportedMediaType",
                                                            value = StoreApiExamples.RENAME_UNSUPPORTED_MEDIA_TYPE)))
                            }))
    })
    public RouterFunction<ServerResponse> storeRoutes(StoreHandler storeHandler) {
        return route(POST(STORES), storeHandler::addStore)
                .andRoute(PATCH(STORE_NAME), storeHandler::updateStoreName);
    }
}
