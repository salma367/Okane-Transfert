package org.example.okanetransfert.repositories;

import org.example.okanetransfert.entities.Currency;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CurrencyRepository
        extends JpaRepository<Currency, Long> {

    Optional<Currency> findByCode(String code);

    List<Currency> findByActiveTrue();

    boolean existsByCode(String code);
}