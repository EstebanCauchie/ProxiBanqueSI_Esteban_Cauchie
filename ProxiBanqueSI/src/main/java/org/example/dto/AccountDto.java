package org.example.dto;

import java.math.BigDecimal;

public record AccountDto(
        Long id,
        String accountNumber,
        BigDecimal balance,
        BigDecimal overdraftLimit,
        Long customerId
) {
}
