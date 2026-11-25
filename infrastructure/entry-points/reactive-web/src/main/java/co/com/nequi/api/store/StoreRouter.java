package co.com.nequi.api.store;

import co.com.nequi.api.dto.NameRequest;
import co.com.nequi.api.dto.StoreResponse;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.MediaType.APPLICATION_PROBLEM_JSON_VALUE;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class StoreRouter {

    static final String FRANCHISE_ID = "franchiseId";
    private static final String STOREES = "/api/v1/franchises/{" + FRANCHISE_ID + "}/stores";

    @Bean
    @RouterOperation(path = STOREES, method = RequestMethod.POST,
            beanClass = StoreHandler.class, beanMethod = "addStore",
            operation = @Operation(operationId = "addStore", summary = "Add a store to a franchise", tags = "Stores",
                    parameters = @Parameter(in = ParameterIn.PATH, name = FRANCHISE_ID, required = true,
                            description = "Franchise identifier (UUID)",
                            example = "7b2e1c3a-9d4f-4b8e-a1c2-5f6e7d8c9b0a"),
                    requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = NameRequest.class),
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
                    }))
    public RouterFunction<ServerResponse> storeRoutes(StoreHandler storeHandler) {
        return route(POST(STOREES), storeHandler::addStore);
    }
}
