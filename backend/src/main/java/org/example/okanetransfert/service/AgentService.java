package org.example.okanetransfert.service;

import org.example.okanetransfert.dto.response.AgentResponseDTO;

import java.util.List;

public interface AgentService {

    AgentResponseDTO getAgentById(Long id);

    AgentResponseDTO getAgentByCode(String agentCode);

    List<AgentResponseDTO> getAllAgents();

    List<AgentResponseDTO> getAgentsByAgency(Long agencyId);
}
