package org.example.okanetransfert.mapper;

import org.example.okanetransfert.dto.response.JournalAuditResponseDTO;
import org.example.okanetransfert.dto.request.AgencyRequestDTO;
import org.example.okanetransfert.dto.response.AgencyResponseDTO;
import org.example.okanetransfert.entity.Agency;
import org.example.okanetransfert.entity.Agent;
import org.example.okanetransfert.entity.Country;
import org.example.okanetransfert.entity.JournalAudit;

import java.util.Set;
import java.util.stream.Collectors;

public class AgencyMapper {

    public static AgencyResponseDTO toDTO(Agency entity) {
        if (entity == null) {
            return null;
        }

        AgencyResponseDTO dto = new AgencyResponseDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setAddress(entity.getAddress());
        dto.setActive(entity.isActive());
        dto.setDailyLimit(entity.getDailyLimit());

        if (entity.getCountries() != null) {
            Set<Long> countryIds = entity.getCountries()
                    .stream()
                    .map(Country::getId)
                    .collect(Collectors.toSet());
            dto.setCountryIds(countryIds);
        }

        if (entity.getAgents() != null) {
            Set<String> agentCodes = entity.getAgents()
                    .stream()
                    .map(Agent::getAgentCode) //identifiant métier
                    .collect(Collectors.toSet());
            dto.setAgentCodes(agentCodes);
        }

        if (entity.getAudit() != null) {
            dto.setAudit(toJournalAuditDTO(entity.getAudit()));
        }

        return dto;
    }

    public static Agency toEntity(AgencyRequestDTO dto) {
        if (dto == null) {
            return null;
        }

        Agency entity = new Agency();
        entity.setName(dto.getName() != null ? dto.getName().trim() : null);
        entity.setAddress(dto.getAddress() != null ? dto.getAddress().trim() : null);
        entity.setActive(dto.getActive() != null && dto.getActive());
        entity.setDailyLimit(dto.getDailyLimit());

        // countries / agents / audit gérés au niveau service
        return entity;
    }

    public static void updateEntityFromDTO(AgencyRequestDTO dto, Agency entity) {
        if (dto == null || entity == null) {
            return;
        }

        entity.setName(dto.getName() != null ? dto.getName().trim() : entity.getName());
        entity.setAddress(dto.getAddress() != null ? dto.getAddress().trim() : entity.getAddress());
        entity.setActive(dto.getActive() != null ? dto.getActive() : entity.isActive());
        entity.setDailyLimit(dto.getDailyLimit() != null ? dto.getDailyLimit() : entity.getDailyLimit());

        // countries / agents / audit gérés au niveau service
    }

    private static JournalAuditResponseDTO toJournalAuditDTO(JournalAudit entity) {
        if (entity == null) {
            return null;
        }

        JournalAuditResponseDTO dto = new JournalAuditResponseDTO();
        dto.setId(entity.getId());
        dto.setAction(entity.getAction());
        dto.setDetail(entity.getDetail());
        dto.setTimeStamp(entity.getTimeStamp());

        if (entity.getTransfer() != null) {
            dto.setTransferId(entity.getTransfer().getId());
        }

        if (entity.getPerformedBy() != null) {
            dto.setAgentCode(entity.getPerformedBy().getAgentCode()); // identifiant métier agent
        }

        if (entity.getAgency() != null) {
            dto.setAgencyId(entity.getAgency().getId());
        }

        return dto;
    }
}