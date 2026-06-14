package org.example.okanetransfert.mapper;

import org.example.okanetransfert.dto.request.CorridorRequestDTO;
import org.example.okanetransfert.entity.Corridor;
import org.example.okanetransfert.dto.response.CorridorResponseDTO;
import org.example.okanetransfert.entity.Country;

public class CorridorMapper {

    // DTO → Entity
    public static Corridor toEntity(CorridorRequestDTO dto, Country sourceCountry,
                                    Country destinationCountry) {
        if (dto == null) return null;

        return Corridor.builder()
                .sourceCountry(sourceCountry)
                .destinationCountry(destinationCountry)
                .active(dto.getActive())
                .fixedCost(dto.getFixedCost() != null ? dto.getFixedCost() : 0.0)
                .build();
    }

    // Entity → DTO
    public static CorridorResponseDTO toDTO(Corridor entity) {
        if (entity == null) return null;

        CorridorResponseDTO dto = new CorridorResponseDTO();
        dto.setId(entity.getId());
        dto.setActive(entity.isActive());
        dto.setFixedCost(entity.getFixedCost());

        if (entity.getSourceCountry() != null) {
            dto.setSourceCountryName(entity.getSourceCountry().getName());
        }

        if (entity.getDestinationCountry() != null) {
            dto.setDestinationCountryName(entity.getDestinationCountry().getName());
        }

        return dto;
    }
}