package org.example.okanetransfert.repositories;

import org.example.okanetransfert.entities.Corridor;
import org.example.okanetransfert.entities.PricingGrid;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PricingGridRepository
        extends JpaRepository<PricingGrid, Long> {

    List<PricingGrid> findByCorridor(Corridor corridor);

    Optional<PricingGrid>
    findByCorridorAndAmountMinLessThanEqualAndAmountMaxGreaterThanEqual(
            Corridor corridor,
            double amount1,
            double amount2
    );
}