package com.ashwin.springaihub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ChatRequest(
        @NotBlank(message = "message must not be blank")
        @Size(max = 20_000, message = "message must not exceed 20,000 characters")
        String message,

        @Size(max = 100, message = "model must not exceed 100 characters")
        @Pattern(regexp = "[A-Za-z0-9._-]+", message = "model contains unsupported characters")
        String model
) {
}
