package org.example.okanetransfert.mapper;

import org.example.okanetransfert.dto.request.CashRegisterRequestDTO;
import org.example.okanetransfert.dto.response.AgencyResponseDTO;
import org.example.okanetransfert.dto.response.AgentResponseDTO;
import org.example.okanetransfert.dto.response.CashRegisterMouvementResponseDTO;
import org.example.okanetransfert.dto.response.CashRegisterResponseDTO;
import org.example.okanetransfert.entity.CashRegister;
import org.example.okanetransfert.entity.CashRegisterMovement;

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
            AgentResponseDTO agentDto = new AgentResponseDTO();
            agentDto.setId(entity.getAgent().getId());
            agentDto.setFirstName(entity.getAgent().getFirstName());
            agentDto.setLastName(entity.getAgent().getLastName());
            agentDto.setEmail(entity.getAgent().getEmail());
            agentDto.setPhoneNumber(entity.getAgent().getPhoneNumber());
            agentDto.setStatus(entity.getAgent().getStatus());
            agentDto.setAgentCode(entity.getAgent().getAgentCode());
            agentDto.setRole(String.valueOf(entity.getAgent().getRole()));
            dto.setAgent(agentDto);
        }

        if (entity.getAgency() != null) {
            AgencyResponseDTO agencyDto = new AgencyResponseDTO();
            agencyDto.setId(entity.getAgency().getId());
            agencyDto.setName(entity.getAgency().getName());
            agencyDto.setAddress(entity.getAgency().getAddress());
            agencyDto.setActive(entity.getAgency().isActive());
            agencyDto.setDailyLimit(entity.getAgency().getDailyLimit());
            dto.setAgency(agencyDto);
        }

        if (entity.getMovements() != null) {
            Set<CashRegisterMouvementResponseDTO> movementDTOs = entity.getMovements()
                    .stream()
                    .map(CashRegisterMapper::toMovementDTO)
                    .collect(Collectors.toSet());
            dto.setMovements(movementDTOs);
        } else {
            dto.setMovements(new HashSet<>());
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

    private static CashRegisterMouvementResponseDTO toMovementDTO(CashRegisterMovement entity) {
        if (entity == null) {
            return null;
        }

        CashRegisterMouvementResponseDTO dto = new CashRegisterMouvementResponseDTO();
        dto.setId(entity.getId());
        dto.setAmount(entity.getAmount());
        dto.setType(entity.getType());
        dto.setDate(entity.getDate());
        if (entity.getTransfer() != null) {
            dto.setTransferId(entity.getTransfer().getId());
            dto.setPayoutCode(entity.getTransfer().getPayoutCode());
            if (entity.getTransfer().getSender() != null) {
                dto.setSenderName(entity.getTransfer().getSender().getFirstName() + " " + entity.getTransfer().getSender().getLastName());
            }
            if (entity.getTransfer().getBeneficiary() != null) {
                dto.setBeneficiaryName(entity.getTransfer().getBeneficiary().getFirstName() + " " + entity.getTransfer().getBeneficiary().getLastName());
            }
        }
        return dto;
    }
}