package org.example.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record AccountCreateDto(
        @NotBlank(message = "Account number cannot be blank")
        String accountNumber,
        BigDecimal balance,
        @PositiveOrZero(message = "Overdraft limit must be positive or zero")
        BigDecimal overdraftLimit,
        @NotNull(message = "Customer id cannot be null")
        Long customerId
) {
}
