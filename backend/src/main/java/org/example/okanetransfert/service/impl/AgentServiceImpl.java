package org.example.okanetransfert.service.impl;

import org.example.okanetransfert.dto.response.AgentResponseDTO;
import org.example.okanetransfert.entity.Agent;
import org.example.okanetransfert.enums.RoleUser;
import org.example.okanetransfert.mapper.UserMapper;
import org.example.okanetransfert.repository.AgentRepository;
import org.example.okanetransfert.repository.AgencyRepository;
import org.example.okanetransfert.security.CustomUserDetails;
import org.example.okanetransfert.service.AgentService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AgentServiceImpl implements AgentService {

    private final AgentRepository agentRepository;
    private final AgencyRepository agencyRepository;
    private final UserMapper userMapper;

    public AgentServiceImpl(
            AgentRepository agentRepository,
            AgencyRepository agencyRepository,
            UserMapper userMapper
    ) {
        this.agentRepository = agentRepository;
        this.agencyRepository = agencyRepository;
        this.userMapper = userMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public AgentResponseDTO getAgentById(Long id) {
        Agent agent = findAgentOrThrow(id);
        return userMapper.toAgentResponseDTO(agent);
    }

    @Override
    @Transactional(readOnly = true)
    public AgentResponseDTO getAgentByCode(String agentCode) {
        Agent agent = agentRepository.findByAgentCode(agentCode)
                .orElseThrow(() -> new RuntimeException("Agent not found with code: " + agentCode));

        return userMapper.toAgentResponseDTO(agent);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AgentResponseDTO> getAllAgents() {
        return agentRepository.findAll()
                .stream()
                .map(userMapper::toAgentResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AgentResponseDTO> getAgentsByAgency(Long agencyId) {
        if (!agencyRepository.existsById(agencyId)) {
            throw new RuntimeException("Agency not found with id: " + agencyId);
        }

        return agentRepository.findByAgencyId(agencyId)
                .stream()
                .map(userMapper::toAgentResponseDTO)
                .toList();
    }

    private Agent findAgentOrThrow(Long id) {
        return agentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Agent not found with id: " + id));
    }

    @Override
    public Long getCurrentAgentId(CustomUserDetails currentUser) {
        if (currentUser == null) {
            throw new AccessDeniedException("Authentication required");
        }

        if (currentUser.getRole() != RoleUser.AGENT) {
            throw new AccessDeniedException("Only clients can access this endpoint");
        }

        return currentUser.getId();
    }
}