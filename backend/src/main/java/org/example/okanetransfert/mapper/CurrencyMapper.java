package org.example.okanetransfert.mapper;

import org.example.okanetransfert.entity.Currency;
import org.example.okanetransfert.dto.request.CurrencyRequestDTO;
import org.example.okanetransfert.dto.response.CurrencyResponseDTO;

public class CurrencyMapper {

    // DTO → Entity
    public static Currency toEntity(CurrencyRequestDTO dto) {
        if (dto == null) return null;

        return Currency.builder()
                .code(dto.getCode() == null ? null : dto.getCode().toLowerCase())
                .name(dto.getName())
                .active(Boolean.TRUE.equals(dto.getActive()))
                .build();
    }

    // Entity → DTO
    public static CurrencyResponseDTO toDTO(Currency entity) {
        if (entity == null) return null;

        CurrencyResponseDTO dto = new CurrencyResponseDTO();
        dto.setId(entity.getId());
        dto.setCode(entity.getCode());
        dto.setName(entity.getName());
        dto.setActive(entity.isActive());

        return dto;
    }
}
