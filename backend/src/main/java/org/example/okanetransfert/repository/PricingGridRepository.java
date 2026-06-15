package org.example.okanetransfert.repository;

import org.example.okanetransfert.entity.Corridor;
import org.example.okanetransfert.entity.PricingGrid;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PricingGridRepository extends JpaRepository<PricingGrid, Long> {

    List<PricingGrid> findByCorridor(Corridor corridor);

    List<PricingGrid> findByCorridorIdOrderByAmountMinAsc(Long corridorId);

    Optional<PricingGrid> findByCorridorAndAmountMinLessThanEqualAndAmountMaxGreaterThanEqual(
            Corridor corridor, double amount1, double amount2);

    @Query("SELECT pg FROM PricingGrid pg WHERE pg.corridor = :corridor " +
           "AND pg.amountMin < :amountMax AND pg.amountMax > :amountMin")
    List<PricingGrid> findOverlapping(@Param("corridor") Corridor corridor,
                                      @Param("amountMin") double amountMin,
                                      @Param("amountMax") double amountMax);

    @Query("SELECT COALESCE(MAX(pg.amountMax), 0) FROM PricingGrid pg WHERE pg.corridor.id = :corridorId")
    double findMaxAmountMaxByCorridorId(@Param("corridorId") Long corridorId);
}
