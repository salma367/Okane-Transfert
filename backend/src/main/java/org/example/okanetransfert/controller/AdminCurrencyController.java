package org.example.okanetransfert.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.okanetransfert.dto.request.CurrencyRequestDTO;
import org.example.okanetransfert.dto.response.CurrencyResponseDTO;
import org.example.okanetransfert.service.CurrencyService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/currencies")
@RequiredArgsConstructor
public class AdminCurrencyController {

    private final CurrencyService currencyService;


    //create a currency
    @PostMapping
    public CurrencyResponseDTO createCurrency(
            @Valid @RequestBody CurrencyRequestDTO request
    ) {
        return currencyService.createCurrency(request);
    }
    // display all currencies
    @GetMapping
    public List<CurrencyResponseDTO> getAllCurrencies() {
        return currencyService.getAllCurrencies();
    }

    //get a specific currency by id
    @GetMapping("/{id}")
    public CurrencyResponseDTO getCurrencyById(
            @PathVariable("id") Long id
    ) {
        return currencyService.getCurrencyById(id);
    }

    //update a currency (change status, change exchange rate..)
    @PutMapping("/{id}")
    public CurrencyResponseDTO updateCurrency(
            @PathVariable("id") Long id,
            @Valid @RequestBody CurrencyRequestDTO request
    ) {
        return currencyService.updateCurrency(id, request);
    }

    @DeleteMapping("/{id}")
    public void deleteCurrency(
            @PathVariable("id") Long id
    ) {
        currencyService.deleteCurrency(id);
    }
}
// all tested