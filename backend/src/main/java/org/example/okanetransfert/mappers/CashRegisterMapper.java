package org.example.okanetransfert.mappers;

import org.example.okanetransfert.dto.request.CashRegisterRequestDTO;
import org.example.okanetransfert.dto.response.CashRegisterResponseDTO;
import org.example.okanetransfert.entities.CashRegister;
import org.example.okanetransfert.entities.CashRegisterMouvement;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

public class CashRegisterMapper {

    public static CashRegisterResponseDTO toDTO(CashRegister entity) {
        if (entity == null) {
            return null;
        }

        CashRegisterResponseDTO dto = new CashRegisterResponseDTO();
        dto.setId(entity.getId());
        dto.setDate(entity.getDate());
        dto.setOpeningBalance(entity.getOpeningBalance());
        dto.setClosingBalance(entity.getClosingBalance());
        dto.setClosed(entity.isClosed());

        if (entity.getAgent() != null) {
            AgentResponseDto agentDto = new AgentResponseDto();
            agentDto.setUserId(entity.getAgent().getUserId());
            agentDto.setFirstName(entity.getAgent().getFirstName());
            agentDto.setLastName(entity.getAgent().getLastName());
            agentDto.setEmail(entity.getAgent().getEmail());
            agentDto.setPhoneNumber(entity.getAgent().getPhoneNumber());
            agentDto.setStatus(entity.getAgent().getStatus());
            agentDto.setAgentId(entity.getAgent().getAgentId());
            agentDto.setRole(entity.getAgent().getRole());
            dto.setAgent(agentDto);
        }

        if (entity.getAgency() != null) {
            AgencyResponseDto agencyDto = new AgencyResponseDto();
            agencyDto.setId(entity.getAgency().getId());
            agencyDto.setName(entity.getAgency().getName());
            agencyDto.setAddress(entity.getAgency().getAddress());
            agencyDto.setActive(entity.getAgency().isActive());
            agencyDto.setDailyLimit(entity.getAgency().getDailyLimit());
            dto.setAgency(agencyDto);
        }

        if (entity.getMouvements() != null) {
            Set<CashRegisterMouvementResponseDTO> mouvementDTOs = entity.getMouvements()
                    .stream()
                    .map(CashRegisterMapper::toMouvementDTO)
                    .collect(Collectors.toSet());
            dto.setMouvements(mouvementDTOs);
        } else {
            dto.setMouvements(new HashSet<>());
        }

        return dto;
    }

    public static CashRegister toEntity(CashRegisterRequestDTO dto) {
        if (dto == null) {
            return null;
        }

        CashRegister entity = new CashRegister();
        entity.setDate(dto.getDate());
        entity.setOpeningBalance(dto.getOpeningBalance());
        entity.setClosingBalance(dto.getClosingBalance());
        entity.setClosed(dto.isClosed());

        return entity;
    }

    private static CashRegisterMouvementResponseDTO toMouvementDTO(CashRegisterMouvement entity) {
        if (entity == null) {
            return null;
        }

        CashRegisterMouvementResponseDTO dto = new CashRegisterMouvementResponseDTO();
        dto.setId(entity.getId());
        dto.setAmount(entity.getAmount());
        dto.setType(entity.getType());
        dto.setDate(entity.getDate());
        return dto;
    }
}