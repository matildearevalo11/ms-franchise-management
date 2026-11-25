package co.com.nequi.api.franchise;

import co.com.nequi.api.dto.FranchiseResponse;
import co.com.nequi.api.dto.NameRequest;
import io.swagger.v3.oas.annotations.Operation;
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

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.MediaType.APPLICATION_PROBLEM_JSON_VALUE;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class FranchiseRouter {

    private static final String FRANCHISES = "/api/v1/franchises";

    @Bean
    @RouterOperation(path = FRANCHISES, method = RequestMethod.POST,
            beanClass = FranchiseHandler.class, beanMethod = "createFranchise",
            operation = @Operation(operationId = "createFranchise", summary = "Create a franchise", tags = "Franchises",
                    requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = NameRequest.class),
                            examples = @ExampleObject(name = "createFranchise",
                                    value = FranchiseApiExamples.CREATE_REQUEST))),
                    responses = {
                            @ApiResponse(responseCode = "201", description = "Franchise created",
                                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = FranchiseResponse.class),
                                            examples = @ExampleObject(name = "created",
                                                    value = FranchiseApiExamples.CREATED))),
                            @ApiResponse(responseCode = "400", description = "Invalid request",
                                    content = @Content(mediaType = APPLICATION_PROBLEM_JSON_VALUE,
                                            schema = @Schema(implementation = ProblemDetail.class),
                                            examples = @ExampleObject(name = "invalidRequest",
                                                    value = FranchiseApiExamples.INVALID_REQUEST))),
                            @ApiResponse(responseCode = "409", description = "A franchise with that name already exists",
                                    content = @Content(mediaType = APPLICATION_PROBLEM_JSON_VALUE,
                                            schema = @Schema(implementation = ProblemDetail.class),
                                            examples = @ExampleObject(name = "alreadyExists",
                                                    value = FranchiseApiExamples.ALREADY_EXISTS))),
                            @ApiResponse(responseCode = "415", description = "Content-Type is not application/json",
                                    content = @Content(mediaType = APPLICATION_PROBLEM_JSON_VALUE,
                                            schema = @Schema(implementation = ProblemDetail.class),
                                            examples = @ExampleObject(name = "unsupportedMediaType",
                                                    value = FranchiseApiExamples.UNSUPPORTED_MEDIA_TYPE)))
                    }))
    public RouterFunction<ServerResponse> franchiseRoutes(FranchiseHandler franchiseHandler) {
        return route(POST(FRANCHISES), franchiseHandler::createFranchise);
    }
}
