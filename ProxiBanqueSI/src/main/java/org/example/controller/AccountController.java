package org.example.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.dto.AccountCreateDto;
import org.example.dto.AccountDto;
import org.example.dto.AccountUpdateDto;
import org.example.service.AccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService service;

    @GetMapping
    List<AccountDto> accounts() {
        return service.allAccounts();
    }

    @GetMapping("{id}")
    ResponseEntity<AccountDto> account(@PathVariable Long id) {
        return service.getAccount(id)
                .map(dto -> ResponseEntity.ok(dto))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    AccountDto createAccount(@RequestBody @Valid AccountCreateDto dto) {
        return service.createAccount(dto);
    }

    @PatchMapping("{id}")
    ResponseEntity<AccountDto> updateAccount(@PathVariable Long id, @RequestBody @Valid AccountUpdateDto dto) {
        return service.updateAccount(id, dto)
                .map(updated -> ResponseEntity.ok(updated))
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("{id}")
    ResponseEntity<Void> deleteAccount(@PathVariable Long id) {
        if (service.deleteAccount(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
