package org.example.okanetransfert.mappers;

import org.example.okanetransfert.entities.Currency;
import org.example.okanetransfert.dto.request.CurrencyRequestDTO;
import org.example.okanetransfert.dto.response.CurrencyResponseDTO;

public class CurrencyMapper {

    // DTO → Entity
    public static Currency toEntity(CurrencyRequestDTO dto) {
        if (dto == null) return null;

        return Currency.builder()
                .code(dto.getCode())
                .name(dto.getName())
                .active(dto.isActive())
                .exchangeRate(dto.getExchangeRate())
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
        dto.setExchangeRate(entity.getExchangeRate());

        return dto;
    }
}
