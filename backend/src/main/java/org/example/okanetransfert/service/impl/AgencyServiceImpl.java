package org.example.okanetransfert.service.impl;

import jakarta.persistence.EntityNotFoundException;
import org.example.okanetransfert.dto.request.AgencyRequestDTO;
import org.example.okanetransfert.dto.response.AgencyResponseDTO;
import org.example.okanetransfert.entity.Agency;
import org.example.okanetransfert.entity.Agent;
import org.example.okanetransfert.entity.Country;
import org.example.okanetransfert.mapper.AgencyMapper;
import org.example.okanetransfert.repository.AgencyRepository;
import org.example.okanetransfert.repository.AgentRepository;
import org.example.okanetransfert.repository.CountryRepository;
import org.example.okanetransfert.service.AgencyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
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
        return AgencyMapper.toDTO(agencyRepository.save(agency));
    }

    @Override
    @Transactional
    public AgencyResponseDTO deactivate(Long id) {
        Agency agency = agencyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Agency not found with id: " + id));
        agency.setActive(false);
        return AgencyMapper.toDTO(agencyRepository.save(agency));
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
}