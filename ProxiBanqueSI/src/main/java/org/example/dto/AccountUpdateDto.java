package org.example.dto;

import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record AccountUpdateDto(
        String accountNumber,
        BigDecimal balance,
        @PositiveOrZero(message = "Overdraft limit must be positive or zero")
        BigDecimal overdraftLimit
) {
}
