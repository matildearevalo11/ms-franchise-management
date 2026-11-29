package co.com.nequi.model.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TechnicalErrorCode {
    SERVICE_UNAVAILABLE("The service is temporarily unavailable, try again later"),
    TIMEOUT("The operation took too long to complete");

    private final String message;
}
