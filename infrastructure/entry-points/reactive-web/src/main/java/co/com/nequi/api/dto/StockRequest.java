package co.com.nequi.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record StockRequest(
        @NotNull(message = "Product stock is required")
        @PositiveOrZero(message = "Product stock must be greater than or equal to 0")
        Integer stock) {
}
