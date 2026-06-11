package org.example.okanetransfert.service.impl;

import org.example.okanetransfert.dto.request.JournalAuditRequestDTO;
import org.example.okanetransfert.dto.response.JournalAuditResponseDTO;
import org.example.okanetransfert.entity.*;
import org.example.okanetransfert.repository.*;
import org.example.okanetransfert.mapper.JournalAuditMapper;
import org.example.okanetransfert.service.JournalAuditService;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class JournalAuditServiceImpl implements JournalAuditService {

    private final JournalAuditRepository repo;
    private final AgencyRepository agencyRepo;
    private final AgentRepository agentRepo;
    private final TransferRepository transferRepo;

    public JournalAuditServiceImpl(
            JournalAuditRepository repo,
            AgencyRepository agencyRepo,
            AgentRepository agentRepo,
            TransferRepository transferRepo
    ) {
        this.repo = repo;
        this.agencyRepo = agencyRepo;
        this.agentRepo = agentRepo;
        this.transferRepo = transferRepo;
    }

    @Override
    public JournalAuditResponseDTO createAudit(JournalAuditRequestDTO dto) {

        Agency agency = agencyRepo.findById(dto.getAgencyId())
                .orElseThrow();

        Agent agent = agentRepo.findByAgentCode(dto.getAgentCode())
                .orElseThrow();

        Transfer transfer = null;

        if (dto.getTransferId() != null) {
            transfer = transferRepo.findById(dto.getTransferId())
                    .orElse(null);
        }

        JournalAudit audit = JournalAuditMapper.toEntity(dto, agency, agent, transfer);

        return JournalAuditMapper.toDTO(repo.save(audit));
    }

    @Override
    public List<JournalAuditResponseDTO> getAll() {
        return repo.findAll()
                .stream()
                .map(JournalAuditMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<JournalAuditResponseDTO> getByAgency(Long agencyId) {

        return repo.findByAgencyId(agencyId)
                .stream()
                .map(JournalAuditMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<JournalAuditResponseDTO> getByAgent(Long agentId) {

        return repo.findByPerformedById(agentId)
                .stream()
                .map(JournalAuditMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<JournalAuditResponseDTO> getByTransfer(Long transferId) {

        return repo.findByTransferId(transferId)
                .stream()
                .map(JournalAuditMapper::toDTO)
                .collect(Collectors.toList());
    }
}
