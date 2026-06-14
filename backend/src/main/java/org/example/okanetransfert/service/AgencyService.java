package org.example.okanetransfert.service;

import org.example.okanetransfert.dto.request.AgencyRequestDTO;
import org.example.okanetransfert.dto.response.AgencyResponseDTO;
import org.example.okanetransfert.dto.response.AgentResponseDTO;

import java.util.List;
import java.util.Set;

public interface AgencyService {

    AgencyResponseDTO create(AgencyRequestDTO dto);

    AgencyResponseDTO getById(Long id);

    List<AgencyResponseDTO> findAll();

    AgencyResponseDTO update(Long id, AgencyRequestDTO dto);

    void delete(Long id);

    AgencyResponseDTO activate(Long id);

    AgencyResponseDTO deactivate(Long id);

    List<AgentResponseDTO> findAgentsByAgency(Long agencyId);

    void attachAgentToAgency(Long agencyId, String agentCode);

    void detachAgentFromAgency(Long agencyId, String agentCode);

    void detachAgentsFromAgency(Long agencyId, Set<String> agentCodes);
}
