package org.example.okanetransfert.mappers;

import org.example.okanetransfert.dto.request.CountryRequestDTO;
import org.example.okanetransfert.dto.response.CountryResponseDTO;
import org.example.okanetransfert.entities.Country;

import java.util.Set;
import java.util.stream.Collectors;

public class CountryMapper {

    public static CountryResponseDTO toDTO(Country entity) {
        if (entity == null) return null;

        CountryResponseDTO dto = new CountryResponseDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setIsoCode(entity.getIsoCode());
        dto.setActive(entity.isActive());

        if (entity.getAgencies() != null) {
            Set<Long> ids = entity.getAgencies().stream()
                    .map(a -> a.getId())
                    .collect(Collectors.toSet());
            dto.setAgencyIds(ids);
        }

        return dto;
    }

    public static Country toEntity(CountryRequestDTO dto) {
        if (dto == null) return null;

        Country entity = new Country();
        entity.setName(dto.getName());
        entity.setIsoCode(dto.getIsoCode());
        entity.setActive(dto.getActive() != null ? dto.getActive() : false);
        // Ne pas remplir 'agencies' ici (gestion séparée via service)
        return entity;
    }
}