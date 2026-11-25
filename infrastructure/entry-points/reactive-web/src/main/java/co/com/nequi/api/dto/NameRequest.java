package co.com.nequi.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NameRequest(
        @NotBlank(message = "is required and must not be blank")
        @Size(max = 100, message = "must have at most {max} characters")
        String name) {
}
