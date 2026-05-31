package org.example.okanetransfert.mapper;

import org.example.okanetransfert.dto.request.CashRegisterMouvementRequestDTO;
import org.example.okanetransfert.dto.response.CashRegisterMouvementResponseDTO;
import org.example.okanetransfert.entity.CashRegister;
import org.example.okanetransfert.entity.CashRegisterMovement;

import java.time.LocalDate;

public class CashRegisterMovementMapper {

    public static CashRegisterMouvementResponseDTO toDTO(CashRegisterMovement entity) {
        if (entity == null) return null;

        return CashRegisterMouvementResponseDTO.builder()
                .id(entity.getId())
                .amount(entity.getAmount())
                .type(entity.getType())
                .date(entity.getDate())
                .cashRegisterId(entity.getCashRegister() != null ? entity.getCashRegister().getId() : null)
                .build();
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