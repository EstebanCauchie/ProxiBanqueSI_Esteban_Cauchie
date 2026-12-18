package org.example.controller;

import org.example.dto.AccountCreateDto;
import org.example.dto.AccountDto;
import org.example.service.AccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AccountController.class)
class AccountControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private AccountService accountService;

    @Test
    void createAccountShouldReturnCreatedDto() throws Exception {
        given(accountService.createAccount(any(AccountCreateDto.class)))
                .willReturn(new AccountDto(1L, "FR001", new BigDecimal("500.00"), new BigDecimal("1000.00"), 1L));

        mvc.perform(post("/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "accountNumber": "FR001",
                                    "balance": 500.00,
                                    "customerId": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value("FR001"))
                .andExpect(jsonPath("$.overdraftLimit").value(1000.00));
    }

    @Test
    void getMissingAccountShouldReturn404AndDeleteShouldReturn204() throws Exception {
        given(accountService.getAccount(99L)).willReturn(Optional.empty());
        given(accountService.deleteAccount(1L)).willReturn(true);

        mvc.perform(get("/accounts/99"))
                .andExpect(status().isNotFound());

        mvc.perform(delete("/accounts/1"))
                .andExpect(status().isNoContent());
    }
}
