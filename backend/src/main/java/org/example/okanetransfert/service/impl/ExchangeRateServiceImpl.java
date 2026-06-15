package org.example.okanetransfert.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.okanetransfert.service.ExchangeRateService;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class ExchangeRateServiceImpl implements ExchangeRateService {

    private static final String PRIMARY_URL  = "https://cdn.jsdelivr.net/npm/@fawazahmed0/currency-api@latest/v1/currencies/%s.json";
    private static final String FALLBACK_URL = "https://latest.currency-api.pages.dev/v1/currencies/%s.min.json";
    private static final long   TTL_MS       = 12 * 60 * 60 * 1000L; // 12 hours

    private final RestTemplate restTemplate;

    /** Cache key: "from_to"  →  {rate, fetchedAt} */
    private final Map<String, CachedRate> cache = new ConcurrentHashMap<>();

    @Override
    public double getRate(String fromCode, String toCode) {
        String from = fromCode.toLowerCase();
        String to   = toCode.toLowerCase();

        if (from.equals(to)) return 1.0;

        String key = from + "_" + to;
        CachedRate cached = cache.get(key);

        if (cached != null && !cached.isExpired()) {
            return cached.rate;
        }

        double rate = fetchRate(from, to);
        cache.put(key, new CachedRate(rate));
        return rate;
    }

    @SuppressWarnings("unchecked")
    private double fetchRate(String from, String to) {
        Map<String, Object> body = null;

        try {
            body = restTemplate.getForObject(String.format(PRIMARY_URL, from), Map.class);
        } catch (Exception ignored) {}

        if (body == null) {
            try {
                body = restTemplate.getForObject(String.format(FALLBACK_URL, from), Map.class);
            } catch (Exception e) {
                throw new RuntimeException("Exchange rate service unavailable for: " + from, e);
            }
        }

        // Response shape: { "date": "...", "<from>": { "<to>": 1.23, ... } }
        Object ratesObj = body.get(from);
        if (!(ratesObj instanceof Map)) {
            throw new RuntimeException("Unexpected exchange rate response format");
        }

        Map<String, Object> rates = (Map<String, Object>) ratesObj;
        Object rateVal = rates.get(to);

        if (rateVal == null) {
            throw new RuntimeException("No rate found for currency: " + to);
        }

        return ((Number) rateVal).doubleValue();
    }

    private static class CachedRate {
        final double rate;
        final long   fetchedAt;

        CachedRate(double rate) {
            this.rate      = rate;
            this.fetchedAt = Instant.now().toEpochMilli();
        }

        boolean isExpired() {
            return Instant.now().toEpochMilli() - fetchedAt > TTL_MS;
        }
    }
}
