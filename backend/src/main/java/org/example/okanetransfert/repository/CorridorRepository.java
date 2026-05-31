package org.example.okanetransfert.repository;

import org.example.okanetransfert.entity.Corridor;
import org.example.okanetransfert.entity.Country;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CorridorRepository
        extends JpaRepository<Corridor, Long> {

    Optional<Corridor> findBySourceCountryAndDestinationCountry(
            Country sourceCountry,
            Country destinationCountry
    );

    List<Corridor> findByActiveTrue();

    boolean existsBySourceCountryAndDestinationCountry(
            Country sourceCountry,
            Country destinationCountry
    );
}