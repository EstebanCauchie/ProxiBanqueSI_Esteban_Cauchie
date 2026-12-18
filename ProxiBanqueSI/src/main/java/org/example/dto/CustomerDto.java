package org.example.dto;

import java.util.List;

public record CustomerDto(
        Long id,
        String lastName,
        String firstName,
        List<AccountDto> accounts
) {
}
