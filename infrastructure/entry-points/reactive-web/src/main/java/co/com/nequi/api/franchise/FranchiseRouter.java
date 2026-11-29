package co.com.nequi.api.franchise;

import co.com.nequi.api.dto.FranchiseRequest;
import co.com.nequi.api.dto.FranchiseResponse;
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

import static co.com.nequi.api.ApiPaths.FRANCHISES;
import static co.com.nequi.api.ApiPaths.FRANCHISE_ID;
import static co.com.nequi.api.ApiPaths.FRANCHISE_NAME;
import static co.com.nequi.api.franchise.FranchiseApiExamples.FRANCHISE_ID_EXAMPLE;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.MediaType.APPLICATION_PROBLEM_JSON_VALUE;
import static org.springframework.web.reactive.function.server.RequestPredicates.PATCH;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class FranchiseRouter {

    @Bean
    @RouterOperations({
            @RouterOperation(path = FRANCHISES, method = RequestMethod.POST,
                    beanClass = FranchiseHandler.class, beanMethod = "createFranchise",
                    operation = @Operation(operationId = "createFranchise", summary = "Create a franchise", tags = "Franchises",
                            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = FranchiseRequest.class),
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
                            })),
            @RouterOperation(path = FRANCHISE_NAME, method = RequestMethod.PATCH,
                    beanClass = FranchiseHandler.class, beanMethod = "updateFranchiseName",
                    operation = @Operation(operationId = "updateFranchiseName", summary = "Rename a franchise",
                            tags = "Franchises",
                            parameters = @Parameter(in = ParameterIn.PATH, name = FRANCHISE_ID, required = true,
                                    description = "Franchise identifier (ObjectId)",
                                    example = FRANCHISE_ID_EXAMPLE),
                            requestBody = @RequestBody(required = true, content = @Content(mediaType = APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = FranchiseRequest.class),
                                    examples = @ExampleObject(name = "renameFranchise",
                                            value = FranchiseApiExamples.RENAME_REQUEST))),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Franchise renamed",
                                            content = @Content(mediaType = APPLICATION_JSON_VALUE,
                                                    schema = @Schema(implementation = FranchiseResponse.class),
                                                    examples = @ExampleObject(name = "renamed",
                                                            value = FranchiseApiExamples.RENAMED))),
                                    @ApiResponse(responseCode = "400", description = "Invalid franchise id or request body",
                                            content = @Content(mediaType = APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class),
                                                    examples = @ExampleObject(name = "invalidRename",
                                                            value = FranchiseApiExamples.INVALID_RENAME))),
                                    @ApiResponse(responseCode = "404", description = "Franchise not found",
                                            content = @Content(mediaType = APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class),
                                                    examples = @ExampleObject(name = "franchiseNotFound",
                                                            value = FranchiseApiExamples.FRANCHISE_NOT_FOUND))),
                                    @ApiResponse(responseCode = "409", description = "Another franchise already has that name",
                                            content = @Content(mediaType = APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class),
                                                    examples = @ExampleObject(name = "nameTaken",
                                                            value = FranchiseApiExamples.NAME_TAKEN))),
                                    @ApiResponse(responseCode = "415", description = "Content-Type is not application/json",
                                            content = @Content(mediaType = APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class),
                                                    examples = @ExampleObject(name = "unsupportedMediaType",
                                                            value = FranchiseApiExamples.RENAME_UNSUPPORTED_MEDIA_TYPE)))
                            }))
    })
    public RouterFunction<ServerResponse> franchiseRoutes(FranchiseHandler franchiseHandler) {
        return route(POST(FRANCHISES), franchiseHandler::createFranchise)
                .andRoute(PATCH(FRANCHISE_NAME), franchiseHandler::updateFranchiseName);
    }
}
