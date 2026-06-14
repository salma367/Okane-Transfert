package org.example.okanetransfert.dao;

import org.example.okanetransfert.entity.ExchangeRate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class ExchangeRateDAO {

    private static final RowMapper<ExchangeRate> ROW_MAPPER = (rs, rowNum) -> ExchangeRate.builder()
            .id(rs.getLong("id"))
            .currencyFrom(rs.getString("currency_from"))
            .currencyTo(rs.getString("currency_to"))
            .rate(rs.getBigDecimal("rate"))
            .updatedAt(rs.getTimestamp("updated_at").toLocalDateTime())
            .build();

    private final JdbcTemplate jdbcTemplate;

    public ExchangeRateDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void saveOrUpdate(String from, String to, BigDecimal rate) {
        jdbcTemplate.update("""
                INSERT INTO exchange_rate (currency_from, currency_to, rate, updated_at)
                VALUES (?, ?, ?, CURRENT_TIMESTAMP)
                ON CONFLICT (currency_from, currency_to)
                DO UPDATE SET rate = EXCLUDED.rate, updated_at = CURRENT_TIMESTAMP
                """, normalize(from), normalize(to), rate);
    }

    public void replaceRatesForSource(String from, Map<String, BigDecimal> rates) {
        String normalizedFrom = normalize(from);

        rates.forEach((to, rate) -> saveOrUpdate(normalizedFrom, to, rate));

        if (rates.isEmpty()) {
            return;
        }

        String placeholders = String.join(",", rates.keySet().stream().map(code -> "?").toList());
        Object[] params = new Object[rates.size() + 1];
        params[0] = normalizedFrom;

        int index = 1;
        for (String currencyTo : rates.keySet()) {
            params[index++] = normalize(currencyTo);
        }

        jdbcTemplate.update("""
                DELETE FROM exchange_rate
                WHERE currency_from = ? AND currency_to NOT IN (
                """ + placeholders + ")",
                params);
    }

    public Optional<BigDecimal> getRate(String from, String to) {
        List<BigDecimal> rates = jdbcTemplate.query("""
                SELECT rate
                FROM exchange_rate
                WHERE currency_from = ? AND currency_to = ?
                """, (rs, rowNum) -> rs.getBigDecimal("rate"), normalize(from), normalize(to));
        return rates.stream().findFirst();
    }

    public List<ExchangeRate> findAll() {
        return jdbcTemplate.query("""
                SELECT id, currency_from, currency_to, rate, updated_at
                FROM exchange_rate
                ORDER BY currency_from, currency_to
                """, ROW_MAPPER);
    }

    private String normalize(String code) {
        return code == null ? null : code.toLowerCase();
    }
}
