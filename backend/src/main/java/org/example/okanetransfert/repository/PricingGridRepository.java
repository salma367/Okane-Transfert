package org.example.okanetransfert.repository;

import org.example.okanetransfert.entity.Corridor;
import org.example.okanetransfert.entity.PricingGrid;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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

    // Check for overlapping intervals in the same corridor
    @Query("SELECT p FROM PricingGrid p WHERE p.corridor = :corridor " +
           "AND p.amountMin < :amountMax AND p.amountMax > :amountMin")
    List<PricingGrid> findOverlapping(
            @Param("corridor") Corridor corridor,
            @Param("amountMin") double amountMin,
            @Param("amountMax") double amountMax);

    // List all pricing grids for a corridor sorted by amountMin ascending
    List<PricingGrid> findByCorridorOrderByAmountMinAsc(Corridor corridor);
    
    // Get by corridor ID
    @Query("SELECT p FROM PricingGrid p WHERE p.corridor.id = :corridorId ORDER BY p.amountMin ASC")
    List<PricingGrid> findByCorridorIdOrderByAmountMinAsc(@Param("corridorId") Long corridorId);

    // Find the maximum amountMax for a given corridor
    @Query("SELECT COALESCE(MAX(p.amountMax), 0) FROM PricingGrid p WHERE p.corridor.id = :corridorId")
    double findMaxAmountMaxByCorridorId(@Param("corridorId") Long corridorId);
}
