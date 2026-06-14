package org.example.okanetransfert.mapper;

import org.example.okanetransfert.dto.request.PricingGridRequestDTO;
import org.example.okanetransfert.entity.Corridor;
import org.example.okanetransfert.entity.PricingGrid;
import org.example.okanetransfert.dto.response.PricingGridResponseDTO;

public class PricingGridMapper {

    public static PricingGrid toEntity(
            PricingGridRequestDTO dto,
            Corridor corridor) {

        return PricingGrid.builder()
                .amountMin(dto.getAmountMin())
                .amountMax(dto.getAmountMax())
                .percentageFee(dto.getPercentageFee())
                .active(true)
                .corridor(corridor)
                .build();
    }


    // Entity → DTO
    public static PricingGridResponseDTO toDTO(PricingGrid entity) {
        if (entity == null) return null;

        PricingGridResponseDTO dto = new PricingGridResponseDTO();

        dto.setId(entity.getId());
        dto.setAmountMin(entity.getAmountMin());
        dto.setAmountMax(entity.getAmountMax());
        dto.setPercentageFee(entity.getPercentageFee());
        dto.setActive(entity.isActive());

        if (entity.getCorridor() != null) {
            dto.setCorridorId(entity.getCorridor().getId());

            if (entity.getCorridor().getSourceCountry() != null) {
                dto.setSourceCountry(entity.getCorridor().getSourceCountry().getName());
            }

            if (entity.getCorridor().getDestinationCountry() != null) {
                dto.setDestinationCountry(entity.getCorridor().getDestinationCountry().getName());
            }
        }

        return dto;
    }
}