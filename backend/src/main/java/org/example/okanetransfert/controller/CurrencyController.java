package org.example.okanetransfert.controller;

import org.example.okanetransfert.dto.request.CurrencyRequestDTO;
import org.example.okanetransfert.dto.response.CurrencyResponseDTO;
import org.example.okanetransfert.service.CurrencyService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/currencies")
public class CurrencyController {

    private final CurrencyService currencyService;

    public CurrencyController(CurrencyService currencyService) {
        this.currencyService = currencyService;
    }

    @PostMapping
    public CurrencyResponseDTO create(@RequestBody CurrencyRequestDTO dto) {
        return currencyService.createCurrency(dto);
    }

    @GetMapping("/{id}")
    public CurrencyResponseDTO getById(@PathVariable("id") Long id) {
        return currencyService.getCurrencyById(id);
    }

    @GetMapping
    public List<CurrencyResponseDTO> getAll() {
        return currencyService.getAllCurrencies();
    }

    @PutMapping("/{id}")
    public CurrencyResponseDTO update(@PathVariable("id") Long id,
                                      @RequestBody CurrencyRequestDTO dto) {
        return currencyService.updateCurrency(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable("id") Long id) {
        currencyService.deleteCurrency(id);
    }
}
