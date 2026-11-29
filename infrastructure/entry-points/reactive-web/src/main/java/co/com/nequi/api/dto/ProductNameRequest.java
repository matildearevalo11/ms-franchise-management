package co.com.nequi.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProductNameRequest(
        @NotBlank(message = "Product name is required")
        @Size(max = 100, message = "Product name must have at most {max} characters")
        String name) {
}
