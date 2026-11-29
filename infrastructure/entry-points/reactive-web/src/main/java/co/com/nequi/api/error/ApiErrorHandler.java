package co.com.nequi.api.error;

import co.com.nequi.api.validation.RequestValidationException;
import co.com.nequi.model.exception.BusinessErrorCode;
import co.com.nequi.model.exception.BusinessException;
import co.com.nequi.model.exception.TechnicalErrorCode;
import co.com.nequi.model.exception.TechnicalException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebInputException;
import org.springframework.web.server.UnsupportedMediaTypeStatusException;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ApiErrorHandler {

    private static final InvalidField UNREADABLE_BODY =
            new InvalidField("body", "Request body is malformed or has a field with the wrong type");

    private final Clock clock;

    public Mono<ServerResponse> handle(Throwable error, ServerRequest request) {
        URI instance = URI.create(request.path());
        return Mono.just(error)
                .ofType(BusinessException.class)
                .map(business -> fromBusiness(business, instance))
                .switchIfEmpty(Mono.just(error)
                        .ofType(TechnicalException.class)
                        .map(technical -> fromTechnical(technical, instance)))
                .switchIfEmpty(Mono.just(error)
                        .ofType(RequestValidationException.class)
                        .map(validation -> invalidRequest(validation.getInvalidFields(), instance)))
                .switchIfEmpty(Mono.just(error)
                        .ofType(UnsupportedMediaTypeStatusException.class)
                        .map(unsupported -> fromApiCode(ApiErrorCode.UNSUPPORTED_MEDIA_TYPE, instance)))
                .switchIfEmpty(Mono.just(error)
                        .ofType(ServerWebInputException.class)
                        .map(unreadable -> invalidRequest(List.of(UNREADABLE_BODY), instance)))
                .switchIfEmpty(Mono.fromSupplier(() -> fromUnexpected(error, instance)))
                .flatMap(problem -> ServerResponse.status(problem.getStatus())
                        .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                        .bodyValue(problem));
    }

    private static HttpStatus statusOf(BusinessErrorCode code) {
        return switch (code) {
            case FRANCHISE_NOT_FOUND, STORE_NOT_FOUND, PRODUCT_NOT_FOUND -> HttpStatus.NOT_FOUND;
            case FRANCHISE_ALREADY_EXISTS, STORE_ALREADY_EXISTS, PRODUCT_ALREADY_EXISTS -> HttpStatus.CONFLICT;
        };
    }

    private static HttpStatus statusOf(TechnicalErrorCode code) {
        return switch (code) {
            case SERVICE_UNAVAILABLE -> HttpStatus.SERVICE_UNAVAILABLE;
            case TIMEOUT -> HttpStatus.GATEWAY_TIMEOUT;
        };
    }

    private ProblemDetail fromBusiness(BusinessException exception, URI instance) {
        BusinessErrorCode code = exception.getErrorCode();
        return problem(statusOf(code), code.name(), code.getMessage(), instance);
    }

    private ProblemDetail fromTechnical(TechnicalException exception, URI instance) {
        TechnicalErrorCode code = exception.getErrorCode();
        log.error("Technical error {} on {}", code, instance, exception);
        return problem(statusOf(code), code.name(), code.getMessage(), instance);
    }

    private ProblemDetail invalidRequest(List<InvalidField> invalidFields, URI instance) {
        ProblemDetail problem = fromApiCode(ApiErrorCode.INVALID_REQUEST, instance);
        problem.setProperty("errors", invalidFields);
        return problem;
    }

    private ProblemDetail fromUnexpected(Throwable error, URI instance) {
        log.error("Unexpected error on {}", instance, error);
        return fromApiCode(ApiErrorCode.INTERNAL_ERROR, instance);
    }

    private ProblemDetail fromApiCode(ApiErrorCode code, URI instance) {
        return problem(code.getStatus(), code.name(), code.getMessage(), instance);
    }

    private ProblemDetail problem(HttpStatus status, String code, String detail, URI instance) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setInstance(instance);
        problem.setProperty("code", code);
        problem.setProperty("timestamp", Instant.now(clock));
        return problem;
    }
}
