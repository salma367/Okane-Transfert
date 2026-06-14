package org.example.okanetransfert.dao;

import org.example.okanetransfert.entity.Currency;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class CurrencyDAO {

    private static final RowMapper<Currency> ROW_MAPPER = (rs, rowNum) -> Currency.builder()
            .id(rs.getLong("id"))
            .code(rs.getString("code"))
            .name(rs.getString("name"))
            .active(rs.getBoolean("active"))
            .build();

    private final JdbcTemplate jdbcTemplate;

    public CurrencyDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void saveOrUpdate(Currency currency) {
        String code = normalize(currency.getCode());
        jdbcTemplate.update("""
                INSERT INTO currencies (code, name, active)
                VALUES (?, ?, ?)
                ON CONFLICT (code)
                DO UPDATE SET name = EXCLUDED.name, active = EXCLUDED.active
                """, code, currency.getName(), currency.isActive());
    }

    public List<Currency> findAllActive() {
        return jdbcTemplate.query("""
                SELECT id, code, name, active
                FROM currencies
                WHERE active = true
                ORDER BY code
                """, ROW_MAPPER);
    }

    public Optional<Currency> findByCode(String code) {
        List<Currency> currencies = jdbcTemplate.query("""
                SELECT id, code, name, active
                FROM currencies
                WHERE code = ?
                """, ROW_MAPPER, normalize(code));
        return currencies.stream().findFirst();
    }

    public Optional<Currency> findById(Long id) {
        List<Currency> currencies = jdbcTemplate.query("""
                SELECT id, code, name, active
                FROM currencies
                WHERE id = ?
                """, ROW_MAPPER, id);
        return currencies.stream().findFirst();
    }

    public void updateById(Long id, Currency currency) {
        jdbcTemplate.update("""
                UPDATE currencies
                SET code = ?, name = ?, active = ?
                WHERE id = ?
                """, normalize(currency.getCode()), currency.getName(), currency.isActive(), id);
    }

    public void deleteById(Long id) {
        jdbcTemplate.update("DELETE FROM currencies WHERE id = ?", id);
    }

    private String normalize(String code) {
        return code == null ? null : code.toLowerCase();
    }
}
