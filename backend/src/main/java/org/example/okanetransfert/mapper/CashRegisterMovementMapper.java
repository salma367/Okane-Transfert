package org.example.okanetransfert.mapper;

import org.example.okanetransfert.dto.request.CashRegisterMouvementRequestDTO;
import org.example.okanetransfert.dto.response.CashRegisterMouvementResponseDTO;
import org.example.okanetransfert.entity.CashRegister;
import org.example.okanetransfert.entity.CashRegisterMovement;

import java.time.LocalDate;

public class CashRegisterMovementMapper {

    public static CashRegisterMouvementResponseDTO toDTO(CashRegisterMovement entity) {
        if (entity == null) return null;

        CashRegisterMouvementResponseDTO dto = CashRegisterMouvementResponseDTO.builder()
                .id(entity.getId())
                .amount(entity.getAmount())
                .type(entity.getType())
                .date(entity.getDate())
                .cashRegisterId(entity.getCashRegister() != null ? entity.getCashRegister().getId() : null)
                .build();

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

    public static CashRegisterMovement toEntity(CashRegisterMouvementRequestDTO dto, CashRegister cashRegister) {
        if (dto == null) return null;

        CashRegisterMovement entity = new CashRegisterMovement();
        entity.setAmount(dto.getAmount());
        entity.setType(dto.getType());
        entity.setDate(LocalDate.now()); // date gérée par le backend
        entity.setCashRegister(cashRegister);

        return entity;
    }
}