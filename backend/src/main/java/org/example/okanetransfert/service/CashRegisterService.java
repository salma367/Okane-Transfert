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
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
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
        String agentCode = dto.getAgentCode() != null ? dto.getAgentCode().trim() : "";
        if (agentCode.isEmpty()) {
            throw new IllegalStateException("Agent is required to create a cash register");
        }

        Agent agent = agentRepository.findByAgentCode(agentCode)
                .orElseThrow(() -> new EntityNotFoundException("Agent not found"));
        ensureAgentIsActive(agent);

        Agency agency = agent.getAgency();
        if (agency == null) {
            throw new IllegalStateException("Agent must belong to an agency");
        }

        if (dto.getAgencyId() != null && !dto.getAgencyId().equals(agency.getId())) {
            throw new IllegalStateException("Agent's agency differs from provided agency");
        }

        CashRegister entity = CashRegisterMapper.toEntity(dto);
        entity.setAgency(agency);
        ensureAgentIsAvailable(agent.getAgentCode(), null);
        entity.setAgent(agent);

        CashRegister saved = cashRegisterRepository.save(entity);
        redistributeAgencyCashRegisters(agency);
        return CashRegisterMapper.toDTO(cashRegisterRepository.findById(saved.getId()).orElse(saved));
    }

    @Transactional(readOnly = true)
    public List<CashRegisterResponseDTO> findAll() {
        return cashRegisterRepository.findAll().stream()
                .map(CashRegisterMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CashRegisterResponseDTO getById(Long id) {
        CashRegister cr = cashRegisterRepository.findByIdWithMovements(id)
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

    @Transactional(readOnly = true)
    public CashRegisterResponseDTO findCurrentOpenByAgentId(Long agentId) {
        CashRegister cashRegister = cashRegisterRepository.findAllByAgent_Id(agentId).stream()
                .filter(cr -> !cr.isClosed())
                .max(Comparator.comparing(CashRegister::getDate).thenComparing(CashRegister::getId))
                .orElseThrow(() -> new EntityNotFoundException("No open CashRegister found for agent"));

        return CashRegisterMapper.toDTO(cashRegister);
    }

    @Transactional
    public CashRegisterResponseDTO update(Long id, CashRegisterRequestDTO dto) {
        CashRegister existing = cashRegisterRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("CashRegister not found"));

        existing.setDate(dto.getDate());
        existing.setOpeningBalance(dto.getOpeningBalance());
        existing.setClosingBalance(dto.getClosingBalance());
        existing.setClosed(dto.isClosed());

        if (existing.getAgency() == null || !existing.getAgency().getId().equals(dto.getAgencyId())) {
            Agency agency = agencyRepository.findById(dto.getAgencyId())
                    .orElseThrow(() -> new EntityNotFoundException("Agency not found"));
            existing.setAgency(agency);
        }

        String agentCode = dto.getAgentCode() != null ? dto.getAgentCode().trim() : "";
        if (agentCode.isEmpty()) {
            existing.setAgent(null);
        } else if (existing.getAgent() == null || !existing.getAgent().getAgentCode().equals(agentCode)) {
            Agent agent = agentRepository.findByAgentCode(agentCode)
                    .orElseThrow(() -> new EntityNotFoundException("Agent not found"));
            ensureAgentIsActive(agent);

            if (agent.getAgency() == null || !agent.getAgency().getId().equals(existing.getAgency().getId())) {
                throw new IllegalStateException("Agent's agency differs from cash register agency");
            }

            ensureAgentIsAvailable(agentCode, existing.getId());
            existing.setAgent(agent);
        }

        CashRegister saved = cashRegisterRepository.save(existing);
        redistributeAgencyCashRegisters(saved.getAgency());
        return CashRegisterMapper.toDTO(cashRegisterRepository.findById(saved.getId()).orElse(saved));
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
        redistributeAgencyCashRegisters(saved.getAgency());
        return CashRegisterMapper.toDTO(cashRegisterRepository.findById(saved.getId()).orElse(saved));
    }

    @Transactional
    public CashRegisterResponseDTO reopen(Long cashRegisterId) {
        CashRegister cr = cashRegisterRepository.findById(cashRegisterId)
                .orElseThrow(() -> new EntityNotFoundException("CashRegister not found"));

        if (!cr.isClosed()) {
            throw new IllegalStateException("CashRegister is already open");
        }

        if (cr.getAgency() != null && !cr.getAgency().isActive()) {
            throw new IllegalStateException("Cannot reopen a cash register while its agency is inactive");
        }

        if (cr.getAgent() != null && Boolean.FALSE.equals(cr.getAgent().getStatus())) {
            throw new IllegalStateException("Cannot reopen a cash register while its agent is inactive");
        }

        cr.setClosed(false);
        cr.setClosingBalance(null);
        CashRegister saved = cashRegisterRepository.save(cr);
        redistributeAgencyCashRegisters(saved.getAgency());
        return CashRegisterMapper.toDTO(cashRegisterRepository.findById(saved.getId()).orElse(saved));
    }

    @Transactional
    public void closeOpenCashRegistersForAgent(Long agentId) {
        List<CashRegister> cashRegisters = cashRegisterRepository.findAllByAgent_Id(agentId);
        Set<Agency> agenciesToRedistribute = cashRegisters.stream()
                .map(CashRegister::getAgency)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        cashRegisters.stream()
                .forEach(cashRegister -> {
                    if (!cashRegister.isClosed()) {
                        cashRegister.setClosingBalance(calculateBalance(cashRegister));
                        cashRegister.setClosed(true);
                    }
                });

        cashRegisterRepository.saveAll(cashRegisters);
        agenciesToRedistribute.forEach(this::redistributeAgencyCashRegisters);
    }

    @Transactional
    public void reopenCashRegistersForAgent(Long agentId) {
        List<CashRegister> cashRegisters = cashRegisterRepository.findAllByAgent_Id(agentId);
        Set<Agency> agenciesToRedistribute = cashRegisters.stream()
                .map(CashRegister::getAgency)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        cashRegisters.stream()
                .filter(CashRegister::isClosed)
                .filter(cr -> cr.getAgency() != null && cr.getAgency().isActive())
                .forEach(cashRegister -> {
                    cashRegister.setClosed(false);
                    cashRegister.setClosingBalance(null);
                });

        if (!cashRegisters.isEmpty()) {
            cashRegisterRepository.saveAll(cashRegisters);
        }
        agenciesToRedistribute.forEach(this::redistributeAgencyCashRegisters);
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

    private void ensureAgentIsActive(Agent agent) {
        if (Boolean.FALSE.equals(agent.getStatus())) {
            throw new IllegalStateException("Cannot assign a cash register to an inactive agent");
        }
    }

    private void ensureAgentIsAvailable(String agentCode, Long currentCashRegisterId) {
        cashRegisterRepository.findAll().stream()
                .filter(existing -> existing.getAgent() != null)
                .filter(existing -> !existing.isClosed())
                .filter(existing -> Objects.equals(existing.getAgent().getAgentCode(), agentCode))
                .filter(existing -> !Objects.equals(existing.getId(), currentCashRegisterId))
                .findFirst()
                .ifPresent(existing -> {
                    throw new IllegalStateException("Agent " + agentCode + " is already assigned to cash register " + existing.getId());
                });
    }

    private void redistributeAgencyCashRegisters(Agency agency) {
        if (agency == null || agency.getId() == null) {
            return;
        }

        List<CashRegister> agencyCashRegisters = cashRegisterRepository.findAllByAgency_Id(agency.getId());
        List<CashRegister> activeCashRegisters = agencyCashRegisters.stream()
                .filter(cashRegister -> !cashRegister.isClosed())
                .sorted(Comparator.comparing(CashRegister::getId))
                .collect(Collectors.toList());

        if (activeCashRegisters.isEmpty()) {
            agencyCashRegisters.forEach(cashRegister -> {
                cashRegister.setOpeningBalance(BigDecimal.ZERO);
                cashRegister.setClosingBalance(null);
            });
            cashRegisterRepository.saveAll(agencyCashRegisters);
            return;
        }

        BigDecimal dailyLimit = agency.getDailyLimit() != null ? agency.getDailyLimit() : BigDecimal.ZERO;
        BigDecimal activeCount = BigDecimal.valueOf(activeCashRegisters.size());
        BigDecimal baseAmount = dailyLimit.divide(activeCount, 2, RoundingMode.DOWN);
        BigDecimal remaining = dailyLimit.subtract(baseAmount.multiply(activeCount));

        for (CashRegister cashRegister : activeCashRegisters) {
            BigDecimal amount = baseAmount;
            if (remaining.compareTo(BigDecimal.ZERO) > 0) {
                amount = amount.add(new BigDecimal("0.01"));
                remaining = remaining.subtract(new BigDecimal("0.01"));
            }
            cashRegister.setOpeningBalance(amount);
            cashRegister.setClosingBalance(null);
        }

        agencyCashRegisters.stream()
                .filter(CashRegister::isClosed)
                .forEach(cashRegister -> {
                    cashRegister.setOpeningBalance(BigDecimal.ZERO);
                    cashRegister.setClosingBalance(null);
                });

        cashRegisterRepository.saveAll(agencyCashRegisters);
    }
}
