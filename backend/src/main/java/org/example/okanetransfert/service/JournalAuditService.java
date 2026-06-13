package org.example.okanetransfert.service;

import org.example.okanetransfert.dto.request.JournalAuditRequestDTO;
import org.example.okanetransfert.dto.response.JournalAuditResponseDTO;

import java.util.List;

public interface JournalAuditService {

    JournalAuditResponseDTO createAudit(JournalAuditRequestDTO dto);

    List<JournalAuditResponseDTO> getAll();

    List<JournalAuditResponseDTO> getByAgency(Long agencyId);

    List<JournalAuditResponseDTO> getByAgent(Long agentId);

    List<JournalAuditResponseDTO> getByTransfer(Long transferId);
}
