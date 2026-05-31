package org.example.okanetransfert.repository;

import org.example.okanetransfert.entity.Corridor;
import org.example.okanetransfert.entity.PricingGrid;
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