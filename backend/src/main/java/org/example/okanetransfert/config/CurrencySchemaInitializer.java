package org.example.okanetransfert.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class CurrencySchemaInitializer {

    private static final Logger log = LoggerFactory.getLogger(CurrencySchemaInitializer.class);

    private final JdbcTemplate jdbcTemplate;
    private boolean initialized;

    public CurrencySchemaInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @EventListener(ContextRefreshedEvent.class)
    public void onContextRefreshed(ContextRefreshedEvent event) {
        // Only the root context should drive schema creation; the child
        // (web/dispatcher) context publishes its own ContextRefreshedEvent.
        if (event.getApplicationContext().getParent() != null) {
            return;
        }
        initialize();
    }

    public synchronized void initialize() {
        if (initialized) {
            return;
        }

        try {

            jdbcTemplate.execute("""
                    CREATE TABLE IF NOT EXISTS currencies (
                        id BIGSERIAL PRIMARY KEY,
                        code VARCHAR(10) NOT NULL,
                        name VARCHAR(255) NOT NULL,
                        active BOOLEAN NOT NULL DEFAULT true
                    )
                    """);
            jdbcTemplate.execute("ALTER TABLE currencies DROP COLUMN IF EXISTS exchange_rate");
            jdbcTemplate.execute("UPDATE currencies SET code = lower(code)");
            jdbcTemplate.execute("""
                    DO $$
                    BEGIN
                        IF NOT EXISTS (
                            SELECT 1
                            FROM pg_constraint
                            WHERE conname = 'currencies_code_unique'
                        ) THEN
                            ALTER TABLE currencies
                            ADD CONSTRAINT currencies_code_unique UNIQUE (code);
                        END IF;
                    END $$;
                    """);
            jdbcTemplate.execute("""
                    CREATE TABLE IF NOT EXISTS exchange_rate (
                        id BIGSERIAL PRIMARY KEY,
                        currency_from VARCHAR(10) NOT NULL,
                        currency_to VARCHAR(10) NOT NULL,
                        rate NUMERIC(18, 8) NOT NULL,
                        updated_at TIMESTAMP NOT NULL,
                        CONSTRAINT exchange_rate_from_to_unique UNIQUE (currency_from, currency_to)
                    )
                    """);
            initialized = true;
            log.info("Currency and exchange_rate schema initialized");
        } catch (Exception exception) {
            log.error("Currency schema initialization failed", exception);
        }
    }
}
