package org.example.okanetransfert.service;

import jakarta.persistence.EntityNotFoundException;
import org.example.okanetransfert.dto.request.CashRegisterRequestDTO;
import org.example.okanetransfert.dto.response.CashRegisterResponseDTO;
import org.example.okanetransfert.entity.Agency;
import org.example.okanetransfert.entity.Agent;
import org.example.okanetransfert.entity.CashRegister;
import org.example.okanetransfert.entity.CashRegisterMovement;
import org.example.okanetransfert.enums.MouvementType;
import org.example.okanetransfert.mapper.CashRegisterMapper;
import org.example.okanetransfert.repository.AgencyRepository;
import org.example.okanetransfert.repository.AgentRepository;
import org.example.okanetransfert.repository.CashRegisterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CashRegisterService {

    @Autowired
    private CashRegisterRepository cashRegisterRepository;
    @Autowired
    private AgentRepository agentRepository;
    @Autowired
    private AgencyRepository agencyRepository;

    @Transactional
    public CashRegisterResponseDTO create(CashRegisterRequestDTO dto) {
        Agent agent = agentRepository.findByAgentCode(dto.getAgentCode())
                .orElseThrow(() -> new EntityNotFoundException("Agent not found"));
        Agency agency = agencyRepository.findById(dto.getAgencyId())
                .orElseThrow(() -> new EntityNotFoundException("Agency not found"));

        if (agent.getAgency() != null && !agent.getAgency().getId().equals(agency.getId())) {
            throw new IllegalStateException("Agent's agency differs from provided agency");
        }

        CashRegister entity = CashRegisterMapper.toEntity(dto);
        entity.setAgent(agent);
        entity.setAgency(agency);

        CashRegister saved = cashRegisterRepository.save(entity);
        return CashRegisterMapper.toDTO(saved);
    }

    @Transactional(readOnly = true)
    public CashRegisterResponseDTO getById(Long id) {
        CashRegister cr = cashRegisterRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("CashRegister not found"));
        return CashRegisterMapper.toDTO(cr);
    }

    @Transactional(readOnly = true)
    public List<CashRegisterResponseDTO> findByAgentId(String agentId) {
        // repo: List<CashRegister> findAllByAgent_AgentId(Long agentId);
        return cashRegisterRepository.findAllByAgent_AgentCode(agentId).stream()
                .map(CashRegisterMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public CashRegisterResponseDTO update(Long id, CashRegisterRequestDTO dto) {
        CashRegister existing = cashRegisterRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("CashRegister not found"));

        existing.setDate(dto.getDate());
        existing.setOpeningBalance(dto.getOpeningBalance());
        existing.setClosingBalance(dto.getClosingBalance());
        existing.setClosed(dto.isClosed());

        if (existing.getAgent() == null || !existing.getAgent().getAgentCode().equals(dto.getAgentCode())) {
            Agent agent = agentRepository.findByAgentCode(dto.getAgentCode())
                    .orElseThrow(() -> new EntityNotFoundException("Agent not found"));
            existing.setAgent(agent);
        }
        if (existing.getAgency() == null || !existing.getAgency().getId().equals(dto.getAgencyId())) {
            Agency agency = agencyRepository.findById(dto.getAgencyId())
                    .orElseThrow(() -> new EntityNotFoundException("Agency not found"));
            existing.setAgency(agency);
        }

        CashRegister saved = cashRegisterRepository.save(existing);
        return CashRegisterMapper.toDTO(saved);
    }

    @Transactional
    public void delete(Long id) {
        if (!cashRegisterRepository.existsById(id)) {
            throw new EntityNotFoundException("CashRegister not found");
        }
        cashRegisterRepository.deleteById(id);
    }

    @Transactional
    public CashRegisterResponseDTO close(Long cashRegisterId) {
        CashRegister cr = cashRegisterRepository.findById(cashRegisterId)
                .orElseThrow(() -> new EntityNotFoundException("CashRegister not found"));

        if (cr.isClosed()) {
            throw new IllegalStateException("CashRegister already closed");
        }
        cr.setClosingBalance(calculateBalance(cr));
        cr.setClosed(true);
        CashRegister saved = cashRegisterRepository.save(cr);
        return CashRegisterMapper.toDTO(saved);
    }

    @Transactional(readOnly = true)
    public BigDecimal calculateBalance(Long cashRegisterId) {
        CashRegister cr = cashRegisterRepository.findById(cashRegisterId)
                .orElseThrow(() -> new EntityNotFoundException("CashRegister not found"));
        return calculateBalance(cr);
    }

    // méthode utilitaire interne
    private BigDecimal calculateBalance(CashRegister cashRegister) {
        if (cashRegister == null) {
            throw new IllegalArgumentException("CashRegister cannot be null");
        }

        BigDecimal balance = cashRegister.getOpeningBalance() != null
                ? cashRegister.getOpeningBalance()
                : BigDecimal.ZERO;

        Set<CashRegisterMovement> mouvements = cashRegister.getMovements();

        if (mouvements != null) {
            for (CashRegisterMovement mouvement : mouvements) {
                if (mouvement == null || mouvement.getAmount() == null || mouvement.getType() == null) {
                    continue;
                }
                // adapte les types selon ton enum
                if (mouvement.getType() == MouvementType.SENDING) {
                    balance = balance.add(mouvement.getAmount());
                } else if (mouvement.getType() == MouvementType.PAYOUT) {
                    balance = balance.subtract(mouvement.getAmount());
                }
            }
        }

        return balance;
    }

    public CashRegister toEntity(CashRegisterRequestDTO dto) {
        return CashRegisterMapper.toEntity(dto);
    }
}