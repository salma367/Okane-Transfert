package org.example.okanetransfert.mappers;


import org.example.okanetransfert.dtos.JournalAuditDTO;
import org.example.okanetransfert.entities.JournalAudit;

public class JournalAuditMapper {


    public static JournalAuditDTO toDTO(JournalAudit entity){

        JournalAuditDTO dto= new JournalAuditDTO();

        dto.setId(entity.getId());

        dto.setAction(entity.getAction());

        dto.setDetail(entity.getDetail());

        dto.setTimeStamp(entity.getTimeStamp());

        dto.setTransferId(entity.getTransfer().getId());

        dto.setAgentId(entity.getPerformedBy().getAgentCode());

        dto.setAgencyId(entity.getAgency().getId());

        return dto;
    }


    public static JournalAudit toEntity(JournalAuditDTO dto){

        JournalAudit entity= new JournalAudit();

        entity.setId(dto.getId());

        entity.setAction(dto.getAction());

        entity.setDetail(dto.getDetail());

        entity.setTimeStamp(dto.getTimeStamp());

        return entity;
    }

}