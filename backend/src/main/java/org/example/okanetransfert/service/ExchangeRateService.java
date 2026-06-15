package org.example.okanetransfert.service;

public interface ExchangeRateService {
    /**
     * Returns the exchange rate from {@code fromCode} to {@code toCode}.
     * The rate is fetched from the external API, cached in memory for 12 hours.
     * If both currencies are the same, returns 1.0.
     */
    double getRate(String fromCode, String toCode);
}
