package co.com.nequi.model.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum BusinessErrorCode {
    FRANCHISE_NOT_FOUND("Franchise was not found"),
    FRANCHISE_ALREADY_EXISTS("A franchise with the same name already exists"),
    STORE_NOT_FOUND("Store was not found in the franchise"),
    STORE_ALREADY_EXISTS("A store with the same name already exists in the franchise"),
    PRODUCT_NOT_FOUND("Product was not found in the store"),
    PRODUCT_ALREADY_EXISTS("A product with the same name already exists in the store");

    private final String message;
}
