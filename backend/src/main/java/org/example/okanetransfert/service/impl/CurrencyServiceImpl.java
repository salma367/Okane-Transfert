package org.example.okanetransfert.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.okanetransfert.dao.CurrencyDAO;
import org.example.okanetransfert.dao.ExchangeRateDAO;
import org.example.okanetransfert.config.CurrencySchemaInitializer;
import org.example.okanetransfert.dto.request.CurrencyRequestDTO;
import org.example.okanetransfert.dto.response.CurrencyApiResponse;
import org.example.okanetransfert.dto.response.CurrencyResponseDTO;
import org.example.okanetransfert.dto.response.ExchangeRateResponseDTO;
import org.example.okanetransfert.entity.Currency;
import org.example.okanetransfert.entity.ExchangeRate;
import org.example.okanetransfert.mapper.CurrencyMapper;
import org.example.okanetransfert.service.CurrencyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Service
public class CurrencyServiceImpl implements CurrencyService {

    private static final Logger log = LoggerFactory.getLogger(CurrencyServiceImpl.class);

    private final CurrencyDAO currencyDAO;
    private final ExchangeRateDAO exchangeRateDAO;
    private final CurrencySchemaInitializer currencySchemaInitializer;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final String primaryApiUrl;
    private final String fallbackApiUrl;
    private final String baseCurrencies;
    private boolean startupSyncDone;

    public CurrencyServiceImpl(CurrencyDAO currencyDAO,
                               ExchangeRateDAO exchangeRateDAO,
                               CurrencySchemaInitializer currencySchemaInitializer,
                               RestTemplate restTemplate,
                               @Value("${currency.api.primary:https://cdn.jsdelivr.net/npm/@fawazahmed0/currency-api@latest/v1}") String primaryApiUrl,
                               @Value("${currency.api.fallback:https://latest.currency-api.pages.dev/v1}") String fallbackApiUrl,
                               @Value("${currency.sync.base-currencies:mad}") String baseCurrencies) {
        this.currencyDAO = currencyDAO;
        this.exchangeRateDAO = exchangeRateDAO;
        this.currencySchemaInitializer = currencySchemaInitializer;
        this.restTemplate = restTemplate;
        this.objectMapper = new ObjectMapper();
        this.primaryApiUrl = primaryApiUrl;
        this.fallbackApiUrl = fallbackApiUrl;
        this.baseCurrencies = baseCurrencies;
    }

    @EventListener(ContextRefreshedEvent.class)
    public void syncAtStartup(ContextRefreshedEvent event) {
        // In a traditional Spring MVC (WAR) application there are two contexts
        // (root + web/dispatcher) and each one publishes its own
        // ContextRefreshedEvent. Only run the startup synchronization once,
        // and only for the (root) context that actually owns this bean, so we
        // never trigger the sync twice or from the child web context.
        if (startupSyncDone) {
            return;
        }
        if (event.getApplicationContext().getParent() != null) {
            return;
        }

        startupSyncDone = true;
        log.info("Running currency/exchange-rate synchronization at startup");
        try {
            currencySchemaInitializer.initialize();
            syncNow();
            log.info("Startup currency/exchange-rate synchronization completed");
        } catch (Exception exception) {
            log.error("Startup currency/exchange-rate synchronization failed", exception);
        }
    }


    @Override
    public CurrencyApiResponse fetchWithFallback(String endpoint) {
        try {
            return fetch(primaryApiUrl, endpoint);
        } catch (Exception primaryException) {
            log.warn("Primary currency API failed for endpoint {}: {}", endpoint, primaryException.getMessage());
            try {
                return fetch(fallbackApiUrl, endpoint);
            } catch (Exception fallbackException) {
                log.error("Fallback currency API failed for endpoint {}: {}", endpoint, fallbackException.getMessage(), fallbackException);
                throw new IllegalStateException("Currency API unavailable", fallbackException);
            }
        }
    }

    @Override
    @Scheduled(
            fixedDelayString = "${currency.sync.currencies-delay-ms:3600000}",
            initialDelayString = "${currency.sync.initial-delay-ms:30000}"
    )
    public void syncCurrencies() {
        try {
            currencySchemaInitializer.initialize();
            CurrencyApiResponse response = fetchWithFallback("/currencies.json");
            for (Map.Entry<String, Object> entry : response.getRawData().entrySet()) {
                if ("date".equalsIgnoreCase(entry.getKey())) {
                    continue;
                }

                Currency currency = Currency.builder()
                        .code(entry.getKey().toLowerCase())
                        .name(String.valueOf(entry.getValue()))
                        .active(true)
                        .build();
                currencyDAO.saveOrUpdate(currency);
            }
            log.info("Currencies synchronized successfully");
        } catch (Exception exception) {
            log.error("Currency synchronization failed", exception);
        }
    }

    @Override
    @Scheduled(
            fixedDelayString = "${currency.sync.rates-delay-ms:900000}",
            initialDelayString = "${currency.sync.initial-delay-ms:30000}"
    )
    public void syncRates() {
        currencySchemaInitializer.initialize();
        for (String baseCurrency : configuredBaseCurrencies()) {
            try {
                syncRatesForBase(baseCurrency);
            } catch (Exception exception) {
                log.error("Exchange rate synchronization failed for {}", baseCurrency, exception);
            }
        }
    }

    @Override
    public void syncNow() {
        syncCurrencies();
        syncRates();
    }

    @Override
    public BigDecimal convert(BigDecimal amount, String from, String to) {
        String normalizedFrom = normalize(from);
        String normalizedTo = normalize(to);
        if (normalizedFrom.equals(normalizedTo)) {
            return amount.setScale(4, RoundingMode.HALF_UP);
        }

        BigDecimal rate = exchangeRateDAO.getRate(normalizedFrom, normalizedTo)
                .orElseThrow(() -> new IllegalArgumentException("Exchange rate not found"));

        return amount.multiply(rate).setScale(4, RoundingMode.HALF_UP);
    }

    @Override
    public List<CurrencyResponseDTO> getAllCurrencies() {
        return currencyDAO.findAllActive()
                .stream()
                .map(CurrencyMapper::toDTO)
                .toList();
    }

    @Override
    public List<ExchangeRateResponseDTO> getAllRates() {
        return exchangeRateDAO.findAll()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    public CurrencyResponseDTO createCurrency(CurrencyRequestDTO dto) {
        Currency currency = CurrencyMapper.toEntity(dto);
        currencyDAO.saveOrUpdate(currency);
        return currencyDAO.findByCode(currency.getCode())
                .map(CurrencyMapper::toDTO)
                .orElseThrow(() -> new IllegalStateException("Currency was not saved"));
    }

    @Override
    public CurrencyResponseDTO getCurrencyById(Long id) {
        return currencyDAO.findById(id)
                .map(CurrencyMapper::toDTO)
                .orElseThrow(() -> new IllegalArgumentException("Currency not found"));
    }

    @Override
    public CurrencyResponseDTO updateCurrency(Long id, CurrencyRequestDTO dto) {
        Currency currency = CurrencyMapper.toEntity(dto);
        currencyDAO.updateById(id, currency);
        return getCurrencyById(id);
    }

    @Override
    public void deleteCurrency(Long id) {
        currencyDAO.deleteById(id);
    }

    private CurrencyApiResponse fetch(String baseUrl, String endpoint) {
        String url = baseUrl.replaceAll("/+$", "") + endpoint;
        String body = restTemplate.getForObject(url, String.class);
        if (body == null || body.isBlank()) {
            throw new RestClientException("Empty response from " + url);
        }

        try {
            Map<String, Object> rawData = objectMapper.readValue(body, new TypeReference<>() {});
            return CurrencyApiResponse.builder()
                    .date(rawData.get("date") == null ? null : String.valueOf(rawData.get("date")))
                    .rawData(rawData)
                    .build();
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to parse currency API response", exception);
        }
    }

    private void syncRatesForBase(String baseCurrency) {
        CurrencyApiResponse response = fetchWithFallback("/currencies/" + baseCurrency + ".json");
        Object ratesNode = response.getRawData().get(baseCurrency);
        if (!(ratesNode instanceof Map<?, ?> rates)) {
            throw new IllegalStateException("Invalid rates payload for " + baseCurrency);
        }

        Map<String, BigDecimal> parsedRates = new LinkedHashMap<>();
        for (Map.Entry<?, ?> entry : rates.entrySet()) {
            try {
                parsedRates.put(normalize(String.valueOf(entry.getKey())), new BigDecimal(String.valueOf(entry.getValue())));
            } catch (NumberFormatException exception) {
                log.warn("Skipping invalid exchange rate {} -> {}: {}", baseCurrency, entry.getKey(), entry.getValue());
            }
        }

        exchangeRateDAO.replaceRatesForSource(baseCurrency, parsedRates);
        log.info("Exchange rates synchronized successfully for {}", baseCurrency);
    }

    private List<String> configuredBaseCurrencies() {
        return Stream.of(baseCurrencies.split(","))
                .map(String::trim)
                .filter(code -> !code.isBlank())
                .map(this::normalize)
                .distinct()
                .toList();
    }

    private ExchangeRateResponseDTO toDTO(ExchangeRate exchangeRate) {
        return ExchangeRateResponseDTO.builder()
                .id(exchangeRate.getId())
                .currencyFrom(exchangeRate.getCurrencyFrom())
                .currencyTo(exchangeRate.getCurrencyTo())
                .rate(exchangeRate.getRate())
                .updatedAt(exchangeRate.getUpdatedAt())
                .build();
    }

    private String normalize(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Currency code is required");
        }
        return code.toLowerCase();
    }
}
