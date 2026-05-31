package org.example.okanetransfert.service;

import org.example.okanetransfert.dto.request.CurrencyRequestDTO;
import org.example.okanetransfert.dto.response.CurrencyResponseDTO;

import java.util.List;

public interface CurrencyService {

    CurrencyResponseDTO createCurrency(CurrencyRequestDTO dto);

    CurrencyResponseDTO getCurrencyById(Long id);

    List<CurrencyResponseDTO> getAllCurrencies();

    CurrencyResponseDTO updateCurrency(Long id, CurrencyRequestDTO dto);

    void deleteCurrency(Long id);
}
