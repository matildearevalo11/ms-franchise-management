package co.com.nequi.model.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum BusinessErrorCode {
    FRANCHISE_ALREADY_EXISTS("A franchise with the same name already exists");

    private final String message;
}
