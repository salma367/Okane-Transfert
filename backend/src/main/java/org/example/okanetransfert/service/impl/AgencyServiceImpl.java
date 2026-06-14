package org.example.okanetransfert.service.impl;

import jakarta.persistence.EntityNotFoundException;
import org.example.okanetransfert.dto.request.AgencyRequestDTO;
import org.example.okanetransfert.dto.request.CashRegisterAssignmentRequestDTO;
import org.example.okanetransfert.dto.response.AgencyResponseDTO;
import org.example.okanetransfert.dto.response.AgentResponseDTO;
import org.example.okanetransfert.entity.Agency;
import org.example.okanetransfert.entity.Agent;
import org.example.okanetransfert.entity.CashRegister;
import org.example.okanetransfert.entity.Country;
import org.example.okanetransfert.mapper.AgencyMapper;
import org.example.okanetransfert.mapper.UserMapper;
import org.example.okanetransfert.repository.AgencyRepository;
import org.example.okanetransfert.repository.AgentRepository;
import org.example.okanetransfert.repository.CashRegisterRepository;
import org.example.okanetransfert.repository.CountryRepository;
import org.example.okanetransfert.service.AgencyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AgencyServiceImpl implements AgencyService {

    @Autowired
    private AgencyRepository agencyRepository;

    @Autowired
    private CountryRepository countryRepository;

    @Autowired
    private AgentRepository agentRepository;

    @Autowired
    private CashRegisterRepository cashRegisterRepository;

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional
    public AgencyResponseDTO create(AgencyRequestDTO dto) {
        Agency agency = AgencyMapper.toEntity(dto);

        // Countries
        if (dto.getCountryIds() != null && !dto.getCountryIds().isEmpty()) {
            Set<Country> countries = new HashSet<>(countryRepository.findAllById(dto.getCountryIds()));
            if (countries.size() != dto.getCountryIds().size()) {
                throw new EntityNotFoundException("One or more countries not found");
            }
            agency.setCountries(countries);
            for (Country country : countries) {
                country.getAgencies().add(agency);
            }
        }

        Agency saved = agencyRepository.save(agency);

        // Agents (optionnel)
        if (dto.getAgentCodes() != null && !dto.getAgentCodes().isEmpty()) {
            attachAgentsToAgency(saved, dto.getAgentCodes());
            saved = agencyRepository.save(saved);
        }

        redistributeCashRegisters(saved);
        return AgencyMapper.toDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AgencyResponseDTO getById(Long id) {
        Agency agency = agencyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Agency not found with id: " + id));
        return AgencyMapper.toDTO(agency);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AgencyResponseDTO> findAll() {
        return agencyRepository.findAll().stream()
                .map(AgencyMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AgencyResponseDTO update(Long id, AgencyRequestDTO dto) {
        Agency existing = agencyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Agency not found with id: " + id));

        AgencyMapper.updateEntityFromDTO(dto, existing);

        // Countries
        if (dto.getCountryIds() != null) {
            Set<Country> countries = new HashSet<>(countryRepository.findAllById(dto.getCountryIds()));
            if (countries.size() != dto.getCountryIds().size()) {
                throw new EntityNotFoundException("One or more countries not found");
            }
            existing.getCountries().forEach(c -> c.getAgencies().remove(existing));
            existing.setCountries(countries);
            countries.forEach(c -> c.getAgencies().add(existing));
        }

        Agency saved = agencyRepository.save(existing);

        // Agents: update partiel = on ajoute/rattache seulement ceux envoyés
        if (dto.getAgentCodes() != null && !dto.getAgentCodes().isEmpty()) {
            attachAgentsToAgency(saved, dto.getAgentCodes());
            saved = agencyRepository.save(saved);
        }

        updateCashRegisters(saved, dto.getCashRegisters());
        redistributeCashRegisters(saved);

        return AgencyMapper.toDTO(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Agency agency = agencyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Agency not found with id: " + id));

        if (agency.getAgents() != null) {
            for (Agent agent : agency.getAgents()) {
                agent.setAgency(null);
            }
            agentRepository.saveAll(agency.getAgents());
        }

        for (Country country : agency.getCountries()) {
            country.getAgencies().remove(agency);
        }
        agency.getCountries().clear();
        agencyRepository.delete(agency);
    }

    @Override
    @Transactional
    public AgencyResponseDTO activate(Long id) {
        Agency agency = agencyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Agency not found with id: " + id));
        agency.setActive(true);

        // Reactivate all agents of this agency
        if (agency.getAgents() != null) {
            for (Agent agent : agency.getAgents()) {
                agent.setStatus(true);
            }
            agentRepository.saveAll(agency.getAgents());
        }

        // Reopen all cash registers of this agency and redistribute the daily limit
        List<CashRegister> agencyCashRegisters = cashRegisterRepository.findAllByAgency_Id(agency.getId());
        for (CashRegister cr : agencyCashRegisters) {
            cr.setClosed(false);
        }
        if (!agencyCashRegisters.isEmpty()) {
            cashRegisterRepository.saveAll(agencyCashRegisters);
        }
        redistributeCashRegisters(agency);

        return AgencyMapper.toDTO(agencyRepository.save(agency));
    }

    @Override
    @Transactional
    public AgencyResponseDTO deactivate(Long id) {
        Agency agency = agencyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Agency not found with id: " + id));
        agency.setActive(false);

        // Deactivate all agents of this agency
        if (agency.getAgents() != null) {
            for (Agent agent : agency.getAgents()) {
                agent.setStatus(false);
            }
            agentRepository.saveAll(agency.getAgents());
        }

        // Close all cash registers of this agency and redistribute the daily limit
        List<CashRegister> agencyCashRegisters = cashRegisterRepository.findAllByAgency_Id(agency.getId());
        for (CashRegister cr : agencyCashRegisters) {
            cr.setClosed(true);
        }
        if (!agencyCashRegisters.isEmpty()) {
            cashRegisterRepository.saveAll(agencyCashRegisters);
        }
        redistributeCashRegisters(agency);

        return AgencyMapper.toDTO(agencyRepository.save(agency));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AgentResponseDTO> findAgentsByAgency(Long agencyId) {
        if (!agencyRepository.existsById(agencyId)) {
            throw new EntityNotFoundException("Agency not found with id: " + agencyId);
        }

        return agentRepository.findByAgencyIdAndStatus(agencyId, true)
                .stream()
                .filter(agent -> agent.getAgentCode() != null && !agent.getAgentCode().isBlank())
                .map(userMapper::toAgentResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void attachAgentToAgency(Long agencyId, String agentCode) {
        Agency agency = agencyRepository.findById(agencyId)
                .orElseThrow(() -> new EntityNotFoundException("Agency not found with id: " + agencyId));

        Agent agent = agentRepository.findByAgentCode(agentCode)
                .orElseThrow(() -> new EntityNotFoundException("Agent not found with code: " + agentCode));

        if (agent.getAgency() != null && !agent.getAgency().getId().equals(agency.getId())) {
            throw new IllegalStateException(
                    "Agent with code " + agentCode + " is already attached to agency " + agent.getAgency().getId()
            );
        }

        agent.setAgency(agency);
        agentRepository.save(agent);
    }

    @Override
    @Transactional
    public void detachAgentFromAgency(Long agencyId, String agentCode) {
        Agency agency = agencyRepository.findById(agencyId)
                .orElseThrow(() -> new EntityNotFoundException("Agency not found with id: " + agencyId));

        Agent agent = agentRepository.findByAgentCode(agentCode)
                .orElseThrow(() -> new EntityNotFoundException("Agent not found with code: " + agentCode));

        if (agent.getAgency() == null || !agent.getAgency().getId().equals(agency.getId())) {
            throw new IllegalStateException(
                    "Agent with code " + agentCode + " is not attached to agency " + agencyId
            );
        }

        agent.setAgency(null);
        agentRepository.save(agent);
    }

    @Override
    @Transactional
    public void detachAgentsFromAgency(Long agencyId, Set<String> agentCodes) {
        if (agentCodes == null || agentCodes.isEmpty()) {
            return;
        }

        Agency agency = agencyRepository.findById(agencyId)
                .orElseThrow(() -> new EntityNotFoundException("Agency not found with id: " + agencyId));

        List<Agent> agents = agentRepository.findByAgentCodeIn(agentCodes);

        if (agents.size() != agentCodes.size()) {
            throw new EntityNotFoundException("One or more agents not found");
        }

        for (Agent agent : agents) {
            if (agent.getAgency() == null || !agent.getAgency().getId().equals(agency.getId())) {
                throw new IllegalStateException(
                        "Agent with code " + agent.getAgentCode() + " is not attached to agency " + agencyId
                );
            }
            agent.setAgency(null);
        }

        agentRepository.saveAll(agents);
    }

    private void attachAgentsToAgency(Agency agency, Set<String> agentCodes) {
        if (agentCodes == null || agentCodes.isEmpty()) {
            return;
        }

        List<Agent> agents = agentRepository.findByAgentCodeIn(agentCodes);
        if (agents.size() != agentCodes.size()) {
            throw new EntityNotFoundException("One or more agents not found");
        }

        for (Agent agent : agents) {
            Agency currentAgency = agent.getAgency();

            if (currentAgency != null && !currentAgency.getId().equals(agency.getId())) {
                throw new IllegalStateException(
                        "Agent with code " + agent.getAgentCode() +
                                " is already attached to agency " + currentAgency.getId()
                );
            }

            agent.setAgency(agency);
        }

        agentRepository.saveAll(agents);
    }

    private void createCashRegisters(Agency agency, Integer cashRegisterCount) {
        int count = cashRegisterCount != null ? cashRegisterCount : 0;
        if (count <= 0) {
            return;
        }

        for (int i = 0; i < count; i++) {
            CashRegister cashRegister = new CashRegister();
            cashRegister.setAgency(agency);
            cashRegister.setDate(LocalDate.now());
            cashRegister.setOpeningBalance(BigDecimal.ZERO);
            cashRegister.setClosingBalance(null);
            cashRegister.setClosed(false);
            agency.getCashRegisters().add(cashRegister);
        }

        agencyRepository.save(agency);
    }

    private void updateCashRegisters(Agency agency, List<CashRegisterAssignmentRequestDTO> cashRegisters) {
        if (cashRegisters == null || cashRegisters.isEmpty()) {
            return;
        }

        Set<String> assignedAgentCodes = new HashSet<>();

        for (CashRegisterAssignmentRequestDTO request : cashRegisters) {
            if (request.getId() == null) {
                continue;
            }

            CashRegister cashRegister = cashRegisterRepository.findById(request.getId())
                    .orElseThrow(() -> new EntityNotFoundException("CashRegister not found with id: " + request.getId()));

            if (cashRegister.getAgency() == null || !cashRegister.getAgency().getId().equals(agency.getId())) {
                throw new IllegalStateException("CashRegister " + request.getId() + " does not belong to agency " + agency.getId());
            }

            if (request.getActive() != null) {
                cashRegister.setClosed(!request.getActive());
            }

            String agentCode = request.getAgentCode() != null ? request.getAgentCode().trim() : "";
            if (agentCode.isEmpty()) {
                cashRegister.setAgent(null);
            } else {
                if (!assignedAgentCodes.add(agentCode)) {
                    throw new IllegalStateException("Agent " + agentCode + " is assigned to more than one cash register");
                }

                Agent agent = agentRepository.findByAgentCode(agentCode)
                        .orElseThrow(() -> new EntityNotFoundException("Agent not found with code: " + agentCode));

                if (Boolean.FALSE.equals(agent.getStatus())) {
                    throw new IllegalStateException("Agent " + agentCode + " is inactive and cannot be assigned to a cash register");
                }

                if (agent.getAgency() == null || !agent.getAgency().getId().equals(agency.getId())) {
                    throw new IllegalStateException("Agent " + agentCode + " does not belong to agency " + agency.getId());
                }

                cashRegisterRepository.findAll().stream()
                        .filter(existing -> existing.getAgent() != null)
                        .filter(existing -> Objects.equals(existing.getAgent().getAgentCode(), agentCode))
                        .filter(existing -> !Objects.equals(existing.getId(), cashRegister.getId()))
                        .findFirst()
                        .ifPresent(existing -> {
                            throw new IllegalStateException("Agent " + agentCode + " is already assigned to cash register " + existing.getId());
                        });

                cashRegister.setAgent(agent);
            }

            cashRegisterRepository.save(cashRegister);
        }
    }

    private void redistributeCashRegisters(Agency agency) {
        List<CashRegister> agencyCashRegisters = cashRegisterRepository.findAllByAgency_Id(agency.getId());
        List<CashRegister> activeCashRegisters = agencyCashRegisters.stream()
                .filter(cashRegister -> !cashRegister.isClosed())
                .sorted((left, right) -> left.getId().compareTo(right.getId()))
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
                .filter(cashRegister -> cashRegister.isClosed())
                .forEach(cashRegister -> {
                    cashRegister.setOpeningBalance(BigDecimal.ZERO);
                    cashRegister.setClosingBalance(null);
                });

        cashRegisterRepository.saveAll(agencyCashRegisters);
    }
}