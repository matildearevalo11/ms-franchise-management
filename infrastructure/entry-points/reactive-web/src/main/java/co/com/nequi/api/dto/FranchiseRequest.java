package co.com.nequi.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FranchiseRequest(
        @NotBlank(message = "Franchise name is required")
        @Size(max = 100, message = "Franchise name must have at most {max} characters")
        String name) {
}
