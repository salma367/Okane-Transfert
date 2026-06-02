package org.example.okanetransfert.service;

import org.example.okanetransfert.dto.response.AgentResponseDTO;
import org.example.okanetransfert.security.CustomUserDetails;

import java.util.List;

public interface AgentService {

    AgentResponseDTO getAgentById(Long id);

    AgentResponseDTO getAgentByCode(String agentCode);

    List<AgentResponseDTO> getAllAgents();

    Long getCurrentAgentId(CustomUserDetails currentUser);

    List<AgentResponseDTO> getAgentsByAgency(Long agencyId);
}
