package org.example.okanetransfert.service;

import jakarta.persistence.EntityNotFoundException;
import org.example.okanetransfert.dto.request.AgencyRequestDTO;
import org.example.okanetransfert.dto.response.AgencyResponseDTO;
import org.example.okanetransfert.entities.Agency;
import org.example.okanetransfert.entities.Agent;
import org.example.okanetransfert.entities.Country;
import org.example.okanetransfert.mappers.AgencyMapper;
import org.example.okanetransfert.repositories.AgencyRepository;
import org.example.okanetransfert.repositories.AgentRepository;
import org.example.okanetransfert.repositories.CountryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AgencyService {

    @Autowired
    private AgencyRepository agencyRepository;

    @Autowired
    private CountryRepository countryRepository;

    @Autowired
    private AgentRepository agentRepository;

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
        if (dto.getAgentIds() != null && !dto.getAgentIds().isEmpty()) {
            attachAgentsToAgency(saved, dto.getAgentIds());
            saved = agencyRepository.save(saved);
        }

        return AgencyMapper.toDTO(saved);
    }

    @Transactional(readOnly = true)
    public AgencyResponseDTO getById(Long id) {
        Agency agency = agencyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Agency not found with id: " + id));
        return AgencyMapper.toDTO(agency);
    }

    @Transactional(readOnly = true)
    public List<AgencyResponseDTO> findAll() {
        return agencyRepository.findAll().stream()
                .map(AgencyMapper::toDTO)
                .collect(Collectors.toList());
    }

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

        // Agents
        if (dto.getAgentIds() != null) {
            // nettoyer les anciens agents rattachés à cette agence mais absents du DTO
            detachMissingAgentsFromAgency(saved, dto.getAgentIds());
            // rattacher ceux demandés
            attachAgentsToAgency(saved, dto.getAgentIds());

            saved = agencyRepository.save(saved);
        }

        return AgencyMapper.toDTO(saved);
    }

    @Transactional
    public void delete(Long id) {
        Agency agency = agencyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Agency not found with id: " + id));

        // Détacher les agents avant suppression (évite incohérence FK selon config)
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

    @Transactional
    public AgencyResponseDTO activate(Long id) {
        Agency agency = agencyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Agency not found with id: " + id));
        agency.setActive(true);
        return AgencyMapper.toDTO(agencyRepository.save(agency));
    }

    @Transactional
    public AgencyResponseDTO deactivate(Long id) {
        Agency agency = agencyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Agency not found with id: " + id));
        agency.setActive(false);
        return AgencyMapper.toDTO(agencyRepository.save(agency));
    }

    private void attachAgentsToAgency(Agency agency, Set<Long> agentIds) {
        if (agentIds == null || agentIds.isEmpty()) {
            return;
        }

        List<Agent> agents = agentRepository.findAllById(agentIds);
        if (agents.size() != agentIds.size()) {
            throw new EntityNotFoundException("One or more agents not found");
        }

        for (Agent agent : agents) {
            Agency currentAgency = agent.getAgency();

            // Déjà rattaché à une autre agence => on bloque
            if (currentAgency != null && !currentAgency.getId().equals(agency.getId())) {
                throw new IllegalStateException(
                        "Agent with userId " + agent.getAgentCode() +
                                " is already attached to agency " + currentAgency.getId()
                );
            }

            // Si déjà dans la même agence, pas de changement
            agent.setAgency(agency);
        }

        agentRepository.saveAll(agents);
    }

    private void detachMissingAgentsFromAgency(Agency agency, Set<Long> requestedAgentIds) {
        if (agency.getAgents() == null || agency.getAgents().isEmpty()) {
            return;
        }

        List<Agent> toDetach = agency.getAgents().stream()
                .filter(agent -> !requestedAgentIds.contains(agent.getAgentCode()))
                .collect(Collectors.toList());

        for (Agent agent : toDetach) {
            agent.setAgency(null);
        }

        if (!toDetach.isEmpty()) {
            agentRepository.saveAll(toDetach);
        }
    }
}