package org.example.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.example.exception.InsufficientFundsException;
import org.example.exception.InvalidTransferAmountException;

import java.math.BigDecimal;

@Entity
@NoArgsConstructor
@Data
public class Account {

    public static final BigDecimal DEFAULT_OVERDRAFT_LIMIT = new BigDecimal("1000.00");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Account number cannot be blank")
    @Column(unique = true, nullable = false)
    private String accountNumber;

    @NotNull(message = "Balance cannot be null")
    @Column(nullable = false)
    private BigDecimal balance = BigDecimal.ZERO;

    @NotNull(message = "Overdraft limit cannot be null")
    @PositiveOrZero(message = "Overdraft limit must be positive or zero")
    @Column(nullable = false)
    private BigDecimal overdraftLimit = DEFAULT_OVERDRAFT_LIMIT;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Customer customer;

    public Account(String accountNumber, BigDecimal balance, Customer customer) {
        this(accountNumber, balance, DEFAULT_OVERDRAFT_LIMIT, customer);
    }

    public Account(String accountNumber, BigDecimal balance, BigDecimal overdraftLimit, Customer customer) {
        this.accountNumber = accountNumber;
        this.balance = balance != null ? balance : BigDecimal.ZERO;
        this.overdraftLimit = overdraftLimit != null ? overdraftLimit : DEFAULT_OVERDRAFT_LIMIT;
        this.customer = customer;
    }

    public boolean canWithdraw(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        return balance.add(overdraftLimit).compareTo(amount) >= 0;
    }

    public void debit(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransferAmountException("Amount must be strictly positive");
        }
        if (!canWithdraw(amount)) {
            throw new InsufficientFundsException("Insufficient funds for account " + accountNumber);
        }
        this.balance = this.balance.subtract(amount);
    }

    public void credit(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransferAmountException("Amount must be strictly positive");
        }
        this.balance = this.balance.add(amount);
    }
}
