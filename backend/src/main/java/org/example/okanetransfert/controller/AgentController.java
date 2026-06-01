package org.example.okanetransfert.controller;

import org.example.okanetransfert.dto.response.AgentResponseDTO;
import org.example.okanetransfert.service.AgentService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/agents")
public class AgentController {

    private final AgentService agentService;

    public AgentController(
            AgentService agentService
    ) {
        this.agentService = agentService;
    }

    /*
     * Get all agents.
     *
     * GET /api/agents
     */
    @GetMapping
    public List<AgentResponseDTO> getAllAgents() {
        return agentService.getAllAgents();
    }

    /*
     * Get agent by id.
     *
     * GET /api/agents/{id}
     */
    @GetMapping("/{id}")
    public AgentResponseDTO getAgentById(
            @PathVariable("id") Long id
    ) {
        return agentService.getAgentById(id);
    }

    /*
     * Get agent by agentCode.
     *
     * GET /api/agents/code/AG-0001
     */
    @GetMapping("/code/{agentCode}")
    public AgentResponseDTO getAgentByCode(
            @PathVariable("agentCode") String agentCode
    ) {
        return agentService.getAgentByCode(agentCode);
    }

    /*
     * Get all agents of one agency.
     *
     * GET /api/agents/agency/1
     */
    @GetMapping("/agency/{agencyId}")
    public List<AgentResponseDTO> getAgentsByAgency(
            @PathVariable("agencyId") Long agencyId
    ) {
        return agentService.getAgentsByAgency(agencyId);
    }
}
