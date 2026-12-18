package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.domain.Account;
import org.example.domain.TransferResult;
import org.example.exception.AccountNotFoundException;
import org.example.exception.InsufficientFundsException;
import org.example.exception.InvalidTransferAmountException;
import org.example.exception.SameAccountTransferException;
import org.example.repository.AccountRepository;
import org.example.repository.TransferResultRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final AccountRepository accountRepository;
    private final TransferResultRepository transferResultRepository;

    @Transactional
    public TransferResult transfer(String sourceAccountNumber, String targetAccountNumber, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransferAmountException("Transfer amount must be strictly positive");
        }
        if (sourceAccountNumber == null || targetAccountNumber == null || sourceAccountNumber.equals(targetAccountNumber)) {
            throw new SameAccountTransferException("Source and target account numbers must be different");
        }

        Account source = accountRepository.findByAccountNumber(sourceAccountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Source account not found: " + sourceAccountNumber));
        Account target = accountRepository.findByAccountNumber(targetAccountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Target account not found: " + targetAccountNumber));

        if (!source.canWithdraw(amount)) {
            throw new InsufficientFundsException("Insufficient funds on account: " + sourceAccountNumber);
        }

        source.debit(amount);
        target.credit(amount);
        accountRepository.save(source);
        accountRepository.save(target);

        TransferResult result = new TransferResult(
                source.getAccountNumber(),
                target.getAccountNumber(),
                amount,
                source.getBalance(),
                target.getBalance(),
                LocalDateTime.now()
        );
        return transferResultRepository.save(result);
    }

    @Transactional(readOnly = true)
    public List<TransferResult> allTransfers() {
        return transferResultRepository.findAll();
    }
}
