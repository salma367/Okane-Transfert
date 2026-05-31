package org.example.okanetransfert.repositories;

import org.example.okanetransfert.entities.Corridor;
import org.example.okanetransfert.entities.Country;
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