package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.domain.Account;
import org.example.domain.Customer;
import org.example.dto.AccountCreateDto;
import org.example.dto.AccountDto;
import org.example.dto.AccountUpdateDto;
import org.example.exception.CustomerNotFoundException;
import org.example.exception.DuplicateAccountNumberException;
import org.example.mapper.AccountMapper;
import org.example.repository.AccountRepository;
import org.example.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final AccountMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<AccountDto> allAccounts() {
        List<Account> accounts = accountRepository.findAll();
        List<AccountDto> dtos = new ArrayList<>(accounts.size());
        for (int i = 0; i < accounts.size(); i++) {
            dtos.add(mapper.toDto(accounts.get(i)));
        }
        return dtos;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AccountDto> getAccount(Long id) {
        return accountRepository.findById(id).map(account -> mapper.toDto(account));
    }

    @Override
    @Transactional
    public AccountDto createAccount(AccountCreateDto dto) {
        if (accountRepository.existsByAccountNumber(dto.accountNumber())) {
            throw new DuplicateAccountNumberException("Account number already exists: " + dto.accountNumber());
        }
        Customer customer = customerRepository.findById(dto.customerId())
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + dto.customerId()));

        Account entity = mapper.toEntity(dto);
        if (entity.getBalance() == null) {
            entity.setBalance(BigDecimal.ZERO);
        }
        if (entity.getOverdraftLimit() == null) {
            entity.setOverdraftLimit(Account.DEFAULT_OVERDRAFT_LIMIT);
        }
        customer.addAccount(entity);
        Account saved = accountRepository.save(entity);
        return mapper.toDto(saved);
    }

    @Override
    @Transactional
    public Optional<AccountDto> updateAccount(Long id, AccountUpdateDto dto) {
        return accountRepository.findById(id).map(existing -> {
            if (dto.accountNumber() != null
                    && !dto.accountNumber().equals(existing.getAccountNumber())
                    && accountRepository.existsByAccountNumber(dto.accountNumber())) {
                throw new DuplicateAccountNumberException("Account number already exists: " + dto.accountNumber());
            }
            mapper.updateEntity(existing, dto);
            return mapper.toDto(existing);
        });
    }

    @Override
    @Transactional
    public boolean deleteAccount(Long id) {
        Optional<Account> existing = accountRepository.findById(id);
        if (existing.isEmpty()) {
            return false;
        }
        Account account = existing.get();
        if (account.getCustomer() != null) {
            account.getCustomer().removeAccount(account);
        }
        accountRepository.delete(account);
        return true;
    }
}
