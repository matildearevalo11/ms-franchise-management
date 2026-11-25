package co.com.nequi.api.validation;

import co.com.nequi.api.error.ApiErrorCode;
import co.com.nequi.api.error.InvalidField;
import lombok.Getter;

import java.util.List;

@Getter
public class RequestValidationException extends RuntimeException {

    private final transient List<InvalidField> invalidFields;

    public RequestValidationException(List<InvalidField> invalidFields) {
        super(ApiErrorCode.INVALID_REQUEST.getMessage(), null, false, false);
        this.invalidFields = List.copyOf(invalidFields);
    }
}
