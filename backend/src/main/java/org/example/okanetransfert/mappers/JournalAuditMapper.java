package org.example.okanetransfert.mappers;


import org.example.okanetransfert.dto.request.JournalAuditRequestDTO;

import org.example.okanetransfert.dto.response.JournalAuditResponseDTO;
import org.example.okanetransfert.entities.Agency;
import org.example.okanetransfert.entities.Agent;
import org.example.okanetransfert.entities.JournalAudit;
import org.example.okanetransfert.entities.Transfer;

import java.time.LocalDateTime;

public class JournalAuditMapper {

    public static JournalAudit toEntity(
            JournalAuditRequestDTO dto,
            Agency agency,
            Agent agent,
            Transfer transfer
    ) {

        JournalAudit j = new JournalAudit();

        j.setAction(dto.getAction());
        j.setDetail(dto.getDetail());
        j.setTimeStamp(LocalDateTime.now());

        j.setAgency(agency);
        j.setPerformedBy(agent);
        j.setTransfer(transfer);

        return j;
    }

    public static JournalAuditResponseDTO toDTO(JournalAudit j) {

        JournalAuditResponseDTO dto = new JournalAuditResponseDTO();

        dto.setId(j.getId());
        dto.setAction(j.getAction());
        dto.setDetail(j.getDetail());
        dto.setTimeStamp(j.getTimeStamp());

        if (j.getAgency() != null)
            dto.setAgencyId(j.getAgency().getId());

        if (j.getPerformedBy() != null)
            dto.setAgentCode(j.getPerformedBy().getAgentCode());

        if (j.getTransfer() != null)
            dto.setTransferId(j.getTransfer().getId());

        return dto;
    }
}