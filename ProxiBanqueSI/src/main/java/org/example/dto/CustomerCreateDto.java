package org.example.dto;

import jakarta.validation.constraints.NotBlank;

public record CustomerCreateDto(
        @NotBlank(message = "Last name cannot be blank")
        String lastName,
        @NotBlank(message = "First name cannot be blank")
        String firstName
) {
}
