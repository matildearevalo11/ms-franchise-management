package co.com.nequi.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ProductRequest(
        @NotBlank(message = "Product name is required")
        @Size(max = 100, message = "Product name must have at most {max} characters")
        String name,

        @NotNull(message = "Product stock is required")
        @PositiveOrZero(message = "Product stock must be greater than or equal to 0")
        Integer stock) {
}
