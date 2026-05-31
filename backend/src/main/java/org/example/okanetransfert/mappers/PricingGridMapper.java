package org.example.okanetransfert.mappers;

import org.example.okanetransfert.dto.request.PricingGridRequestDTO;
import org.example.okanetransfert.entities.Corridor;
import org.example.okanetransfert.entities.PricingGrid;
import org.example.okanetransfert.dto.response.PricingGridResponseDTO;

public class PricingGridMapper {

    public static PricingGrid toEntity(
            PricingGridRequestDTO dto,
            Corridor corridor) {

        return PricingGrid.builder()
                .amountMin(dto.getAmountMin())  //Sans Builder pricingGrid.setAmountMin(dto.getAmountMin());
                .amountMax(dto.getAmountMax())
                .fixedCost(dto.getFixedCost())
                .percentageFee(dto.getPercentageFee())
                .agencyShare(dto.getAgencyShare())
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
        dto.setFixedCost(entity.getFixedCost());
        dto.setPercentageFee(entity.getPercentageFee());
        dto.setAgencyShare(entity.getAgencyShare());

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