package org.example.okanetransfert.service.impl;

import jakarta.transaction.Transactional;
import org.example.okanetransfert.dto.request.CurrencyRequestDTO;
import org.example.okanetransfert.dto.response.CurrencyResponseDTO;
import org.example.okanetransfert.entity.Currency;
import org.example.okanetransfert.mapper.CurrencyMapper;
import org.example.okanetransfert.repository.CurrencyRepository;
import org.example.okanetransfert.service.CurrencyService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class CurrencyServiceImpl implements CurrencyService {

    private final CurrencyRepository currencyRepository;

    public CurrencyServiceImpl(CurrencyRepository currencyRepository) {
        this.currencyRepository = currencyRepository;
    }

    @Override
    public CurrencyResponseDTO createCurrency(
            CurrencyRequestDTO dto) {

        Currency currency =
                CurrencyMapper.toEntity(dto);

        Currency saved =
                currencyRepository.save(currency);

        return CurrencyMapper.toDTO(saved);
    }

    @Override
    public CurrencyResponseDTO getCurrencyById(Long id) {

        Currency currency =
                currencyRepository.findByCode(id)
                        .orElseThrow(() ->
                                new RuntimeException("Currency not found"));

        return CurrencyMapper.toDTO(currency);
    }

    @Override
    public List<CurrencyResponseDTO> getAllCurrencies() {

        return currencyRepository.findAll()
                .stream()
                .map(CurrencyMapper::toDTO)
                .toList();
    }
    @Override
    public CurrencyResponseDTO updateCurrency(Long id, CurrencyRequestDTO dto) {

        Currency currency = currencyRepository.findByCode(id)
                .orElseThrow(() -> new RuntimeException("Currency not found"));

        if(dto.getCode() != null){
            currency.setCode(dto.getCode());
        }
        if(dto.getName() != null){
            currency.setName(dto.getName());
        }
        if(dto.getActive() != null){
            currency.setActive(dto.getActive());
        }
        if(dto.getExchangeRate() != null){
            currency.setExchangeRate(dto.getExchangeRate());
        }

        Currency updated = currencyRepository.save(currency);

        return CurrencyMapper.toDTO(updated);
    }

    @Override
    public void deleteCurrency(Long id) {
        currencyRepository.deleteById(id);
    }
}
