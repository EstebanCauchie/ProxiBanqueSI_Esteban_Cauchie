package org.example.service;

import org.example.dto.AccountCreateDto;
import org.example.dto.AccountDto;
import org.example.dto.AccountUpdateDto;

import java.util.List;
import java.util.Optional;

public interface AccountService {

    List<AccountDto> allAccounts();

    Optional<AccountDto> getAccount(Long id);

    AccountDto createAccount(AccountCreateDto dto);

    Optional<AccountDto> updateAccount(Long id, AccountUpdateDto dto);

    boolean deleteAccount(Long id);
}
