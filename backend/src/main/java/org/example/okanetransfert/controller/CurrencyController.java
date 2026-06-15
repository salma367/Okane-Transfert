package org.example.okanetransfert.controller;

import org.example.okanetransfert.dto.response.CurrencyResponseDTO;
import org.example.okanetransfert.dto.response.ExchangeRateResponseDTO;
import org.example.okanetransfert.service.CurrencyService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CurrencyController {

    private final CurrencyService currencyService;

    public CurrencyController(CurrencyService currencyService) {
        this.currencyService = currencyService;
    }

    @GetMapping("/currencies")
    public List<CurrencyResponseDTO> getCurrencies() {
        return currencyService.getAllCurrencies();
    }

    @GetMapping("/rates")
    public List<ExchangeRateResponseDTO> getRates() {
        return currencyService.getAllRates();
    }

    @GetMapping("/convert")
    public Map<String, Object> convert(@RequestParam("amount") BigDecimal amount,
                                       @RequestParam("from") String from,
                                       @RequestParam("to") String to) {
        BigDecimal convertedAmount = currencyService.convert(amount, from, to);
        return Map.of(
                "amount", amount,
                "from", from.toLowerCase(),
                "to", to.toLowerCase(),
                "convertedAmount", convertedAmount
        );
    }
}
