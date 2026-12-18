package org.example.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TransferRequestDto(
        @NotBlank(message = "Source account number cannot be blank")
        String sourceAccountNumber,
        @NotBlank(message = "Target account number cannot be blank")
        String targetAccountNumber,
        @NotNull(message = "Amount cannot be null")
        BigDecimal amount
) {
}
