package org.example.controller;

import org.example.domain.TransferResult;
import org.example.dto.TransferResultDto;
import org.example.exception.AccountNotFoundException;
import org.example.exception.InsufficientFundsException;
import org.example.mapper.TransferResultMapper;
import org.example.service.TransferService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransferController.class)
class TransferControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private TransferService transferService;

    @MockitoBean
    private TransferResultMapper mapper;

    @Test
    void transferShouldReturnResultDto() throws Exception {
        LocalDateTime now = LocalDateTime.of(2026, 12, 18, 16, 0);
        TransferResult entity = new TransferResult(
                "FR001", "FR002",
                new BigDecimal("100.00"),
                new BigDecimal("400.00"),
                new BigDecimal("300.00"),
                now
        );
        entity.setId(1L);
        TransferResultDto dto = new TransferResultDto(
                1L, "FR001", "FR002",
                new BigDecimal("100.00"),
                new BigDecimal("400.00"),
                new BigDecimal("300.00"),
                now
        );

        given(transferService.transfer("FR001", "FR002", new BigDecimal("100.00"))).willReturn(entity);
        given(mapper.toDto(any(TransferResult.class))).willReturn(dto);

        mvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "sourceAccountNumber": "FR001",
                                    "targetAccountNumber": "FR002",
                                    "amount": 100.00
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sourceAccountNumber").value("FR001"))
                .andExpect(jsonPath("$.sourceNewBalance").value(400.00));
    }

    @Test
    void transferShouldMapBusinessExceptionsToHttpStatuses() throws Exception {
        given(transferService.transfer("FR001", "FR002", new BigDecimal("5000.00")))
                .willThrow(new InsufficientFundsException("Insufficient funds"));

        mvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "sourceAccountNumber": "FR001",
                                    "targetAccountNumber": "FR002",
                                    "amount": 5000.00
                                }
                                """))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.error").value("Insufficient funds"));

        given(transferService.transfer("MISSING", "FR002", new BigDecimal("50.00")))
                .willThrow(new AccountNotFoundException("Source account not found"));

        mvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "sourceAccountNumber": "MISSING",
                                    "targetAccountNumber": "FR002",
                                    "amount": 50.00
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Source account not found"));
    }
}
