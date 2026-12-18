package org.example.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.domain.TransferResult;
import org.example.dto.TransferRequestDto;
import org.example.dto.TransferResultDto;
import org.example.mapper.TransferResultMapper;
import org.example.service.TransferService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("transfers")
@RequiredArgsConstructor
public class TransferController {

    private final TransferService transferService;
    private final TransferResultMapper mapper;

    @GetMapping
    List<TransferResultDto> transfers() {
        List<TransferResult> results = transferService.allTransfers();
        List<TransferResultDto> dtos = new ArrayList<>(results.size());
        for (int i = 0; i < results.size(); i++) {
            dtos.add(mapper.toDto(results.get(i)));
        }
        return dtos;
    }

    @PostMapping
    TransferResultDto transfer(@RequestBody @Valid TransferRequestDto dto) {
        TransferResult result = transferService.transfer(
                dto.sourceAccountNumber(),
                dto.targetAccountNumber(),
                dto.amount()
        );
        return mapper.toDto(result);
    }
}
