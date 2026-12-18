package org.example.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransferResultDto(
        Long id,
        String sourceAccountNumber,
        String targetAccountNumber,
        BigDecimal amount,
        BigDecimal sourceNewBalance,
        BigDecimal targetNewBalance,
        LocalDateTime executedAt
) {
}
