package org.example.okanetransfert.controller;

import lombok.RequiredArgsConstructor;
import org.example.okanetransfert.dto.response.AgentResponseDTO;
import org.example.okanetransfert.security.CustomUserDetails;
import org.example.okanetransfert.service.AgentService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/agents")
@RequiredArgsConstructor
public class AgentController {

    private final AgentService agentService;

    /**
     * GET /api/agents
     */
    @GetMapping
    public List<AgentResponseDTO> getAllAgents() {
        return agentService.getAllAgents();
    }

    /*
     * GET /api/agents/{id}
     */
    @GetMapping("/me")
    public AgentResponseDTO getAgentById(
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        Long agentId = agentService.getCurrentAgentId(currentUser);
        return agentService.getAgentById(agentId);
    }

    /**
     * GET /api/agents/code/AG-0001
     */
    @GetMapping("/code/{agentCode}")
    public AgentResponseDTO getAgentByCode(
            @PathVariable("agentCode") String agentCode
    ) {
        return agentService.getAgentByCode(agentCode);
    }


    /*
     * GET /api/agents/agency/1
     */
    @GetMapping("/agency/{agencyId}")
    public List<AgentResponseDTO> getAgentsByAgency(
            @PathVariable("agencyId") Long agencyId
    ) {
        return agentService.getAgentsByAgency(agencyId);
    }
}
