package co.com.nequi.api.validation;

import co.com.nequi.api.error.InvalidField;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class RequestValidator {

    private static final Pattern UUID_FORMAT = Pattern.compile(
            "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$");

    private final Validator validator;

    public <T> Mono<T> body(ServerRequest request, Class<T> type) {
        return request.bodyToMono(type)
                .switchIfEmpty(Mono.error(() -> invalid("body", "must not be empty")))
                .flatMap(this::validate);
    }

    public Mono<String> pathId(ServerRequest request, String variable) {
        return Mono.just(request.pathVariable(variable))
                .filter(UUID_FORMAT.asMatchPredicate())
                .switchIfEmpty(Mono.error(() -> invalid(variable, "must be a valid UUID")));
    }

    private <T> Mono<T> validate(T body) {
        return Mono.fromCallable(() -> validator.validate(body))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable)
                .map(violation -> new InvalidField(violation.getPropertyPath().toString(), violation.getMessage()))
                .sort(Comparator.comparing(InvalidField::field))
                .collectList()
                .flatMap(invalidFields -> Mono.just(body)
                        .filter(valid -> invalidFields.isEmpty())
                        .switchIfEmpty(Mono.error(() -> new RequestValidationException(invalidFields))));
    }

    private static RequestValidationException invalid(String field, String message) {
        return new RequestValidationException(List.of(new InvalidField(field, message)));
    }
}
