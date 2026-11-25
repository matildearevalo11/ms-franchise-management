package co.com.nequi.model.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum BusinessErrorCode {
    FRANCHISE_NOT_FOUND("Franchise was not found"),
    FRANCHISE_ALREADY_EXISTS("A franchise with the same name already exists"),
    STORE_ALREADY_EXISTS("A store with the same name already exists in the franchise");

    private final String message;
}
