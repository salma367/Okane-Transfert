package org.example.okanetransfert.mappers;

import org.example.okanetransfert.dto.request.CashRegisterMouvementRequestDTO;
import org.example.okanetransfert.dto.response.CashRegisterMouvementResponseDTO;
import org.example.okanetransfert.entities.CashRegister;
import org.example.okanetransfert.entities.CashRegisterMouvement;

import java.time.LocalDate;

public class CashRegisterMouvementMapper {

    public static CashRegisterMouvementResponseDTO toDTO(CashRegisterMouvement entity) {
        if (entity == null) return null;

        return CashRegisterMouvementResponseDTO.builder()
                .id(entity.getId())
                .amount(entity.getAmount())
                .type(entity.getType())
                .date(entity.getDate())
                .cashRegisterId(entity.getCashRegister() != null ? entity.getCashRegister().getId() : null)
                .build();
    }

    public static CashRegisterMouvement toEntity(CashRegisterMouvementRequestDTO dto, CashRegister cashRegister) {
        if (dto == null) return null;

        CashRegisterMouvement entity = new CashRegisterMouvement();
        entity.setAmount(dto.getAmount());
        entity.setType(dto.getType());
        entity.setDate(LocalDate.now()); // date gérée par le backend
        entity.setCashRegister(cashRegister);

        return entity;
    }
}