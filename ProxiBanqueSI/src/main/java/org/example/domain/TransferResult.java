package org.example.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@NoArgsConstructor
@Data
public class TransferResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String sourceAccountNumber;

    @Column(nullable = false)
    private String targetAccountNumber;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false)
    private BigDecimal sourceNewBalance;

    @Column(nullable = false)
    private BigDecimal targetNewBalance;

    @Column(nullable = false)
    private LocalDateTime executedAt;

    public TransferResult(
            String sourceAccountNumber,
            String targetAccountNumber,
            BigDecimal amount,
            BigDecimal sourceNewBalance,
            BigDecimal targetNewBalance,
            LocalDateTime executedAt
    ) {
        this.sourceAccountNumber = sourceAccountNumber;
        this.targetAccountNumber = targetAccountNumber;
        this.amount = amount;
        this.sourceNewBalance = sourceNewBalance;
        this.targetNewBalance = targetNewBalance;
        this.executedAt = executedAt;
    }
}
