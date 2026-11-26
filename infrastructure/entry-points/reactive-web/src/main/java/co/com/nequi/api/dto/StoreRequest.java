package co.com.nequi.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StoreRequest(
        @NotBlank(message = "Store name is required")
        @Size(max = 100, message = "Store name must have at most {max} characters")
        String name) {
}
