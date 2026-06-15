package org.example.okanetransfert.service;

import org.example.okanetransfert.dto.request.CurrencyRequestDTO;
import org.example.okanetransfert.dto.response.CurrencyApiResponse;
import org.example.okanetransfert.dto.response.CurrencyResponseDTO;
import org.example.okanetransfert.dto.response.ExchangeRateResponseDTO;

import java.math.BigDecimal;
import java.util.List;

public interface CurrencyService {

    CurrencyApiResponse fetchWithFallback(String endpoint);

    void syncCurrencies();

    void syncRates();

    void syncNow();

    BigDecimal convert(BigDecimal amount, String from, String to);

    List<CurrencyResponseDTO> getAllCurrencies();

    List<ExchangeRateResponseDTO> getAllRates();

    CurrencyResponseDTO createCurrency(CurrencyRequestDTO dto);

    CurrencyResponseDTO getCurrencyById(Long id);

    CurrencyResponseDTO updateCurrency(Long id, CurrencyRequestDTO dto);

    void deleteCurrency(Long id);
}
