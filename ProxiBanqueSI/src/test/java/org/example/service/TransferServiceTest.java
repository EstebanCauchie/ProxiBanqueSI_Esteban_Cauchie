package org.example.service;

import org.example.domain.Account;
import org.example.domain.Customer;
import org.example.domain.TransferResult;
import org.example.exception.AccountNotFoundException;
import org.example.exception.InsufficientFundsException;
import org.example.exception.InvalidTransferAmountException;
import org.example.exception.SameAccountTransferException;
import org.example.repository.AccountRepository;
import org.example.repository.CustomerRepository;
import org.example.repository.TransferResultRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Import(TransferService.class)
class TransferServiceTest {

    @Autowired
    private TransferService transferService;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransferResultRepository transferResultRepository;

    @Test
    void transferShouldDebitSourceCreditTargetAndPersistResult() {
        Customer customer = customerRepository.save(new Customer("Dupont", "Jean"));
        accountRepository.save(new Account("FR001", new BigDecimal("500.00"), customer));
        accountRepository.save(new Account("FR002", new BigDecimal("200.00"), customer));

        TransferResult result = transferService.transfer("FR001", "FR002", new BigDecimal("150.00"));

        assertThat(result.getId()).isNotNull();
        assertThat(result.getSourceNewBalance()).isEqualByComparingTo("350.00");
        assertThat(result.getTargetNewBalance()).isEqualByComparingTo("350.00");
        assertThat(result.getExecutedAt()).isNotNull();
        assertThat(transferResultRepository.count()).isEqualTo(1);
    }

    @Test
    void transferShouldFailWhenExceedingOverdraftLimit() {
        Customer customer = customerRepository.save(new Customer("Martin", "Luc"));
        accountRepository.save(new Account("FR003", new BigDecimal("100.00"), new BigDecimal("1000.00"), customer));
        accountRepository.save(new Account("FR004", new BigDecimal("200.00"), customer));

        assertThatThrownBy(() -> transferService.transfer("FR003", "FR004", new BigDecimal("1200.00")))
                .isInstanceOf(InsufficientFundsException.class);
    }

    @Test
    void transferShouldFailForInvalidAmountSameAccountOrMissingAccount() {
        assertThatThrownBy(() -> transferService.transfer("FR001", "FR002", BigDecimal.ZERO))
                .isInstanceOf(InvalidTransferAmountException.class);

        assertThatThrownBy(() -> transferService.transfer("FR001", "FR001", new BigDecimal("10.00")))
                .isInstanceOf(SameAccountTransferException.class);

        assertThatThrownBy(() -> transferService.transfer("UNKNOWN", "FR002", new BigDecimal("10.00")))
                .isInstanceOf(AccountNotFoundException.class);
    }
}
