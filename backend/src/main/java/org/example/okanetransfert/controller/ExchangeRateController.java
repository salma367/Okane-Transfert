package org.example.okanetransfert.controller;

import lombok.RequiredArgsConstructor;
import org.example.okanetransfert.dao.ExchangeRateDAO;
import org.example.okanetransfert.dto.response.ExchangeRateResponseDTO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/rates")
@RequiredArgsConstructor
public class ExchangeRateController {

    private final ExchangeRateDAO exchangeRateDAO;

    @GetMapping
    public List<ExchangeRateResponseDTO> getAll() {
        return exchangeRateDAO.findAll().stream()
                .map(r -> ExchangeRateResponseDTO.builder()
                        .id(r.getId())
                        .currencyFrom(r.getCurrencyFrom())
                        .currencyTo(r.getCurrencyTo())
                        .rate(r.getRate())
                        .updatedAt(r.getUpdatedAt())
                        .build())
                .toList();
    }
}
