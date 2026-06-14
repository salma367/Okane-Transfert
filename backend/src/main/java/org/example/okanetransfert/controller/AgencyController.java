package org.example.okanetransfert.controller;

import org.example.okanetransfert.dto.request.AgencyRequestDTO;
import org.example.okanetransfert.dto.response.AgencyResponseDTO;
import org.example.okanetransfert.dto.response.AgentResponseDTO;
import org.example.okanetransfert.service.AgencyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

/* add @PreAuthorize("hasRole('role')") to protect routes to a single role */

@RestController
@RequestMapping("/api/agencies")
public class AgencyController {
    @Autowired
    private AgencyService agencyService;

    @PostMapping
    public ResponseEntity<AgencyResponseDTO> create(@RequestBody AgencyRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(agencyService.create(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AgencyResponseDTO> getById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(agencyService.getById(id));
    }

    @GetMapping
    public ResponseEntity<?> findAll() {
        return ResponseEntity.ok(agencyService.findAll());
    }

    @PutMapping("/{id}")
    public ResponseEntity<AgencyResponseDTO> update(@PathVariable("id") Long id, @RequestBody AgencyRequestDTO dto) {
        return ResponseEntity.ok(agencyService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        agencyService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<AgencyResponseDTO> activate(@PathVariable("id") Long id) {
        return ResponseEntity.ok(agencyService.activate(id));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<AgencyResponseDTO> deactivate(@PathVariable("id") Long id) {
        return ResponseEntity.ok(agencyService.deactivate(id));
    }

    @PostMapping("/{agencyId}/agents/{agentCode}")
    public ResponseEntity<Void> attachAgent(
            @PathVariable("agencyId") Long agencyId,
            @PathVariable("agentCode") String agentCode
    ) {
        agencyService.attachAgentToAgency(agencyId, agentCode);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{agencyId}/agents")
    public ResponseEntity<Void> attachAgents(
            @PathVariable("agencyId") Long agencyId,
            @RequestBody Set<String> agentCodes
    ) {
        for (String agentCode : agentCodes) {
            agencyService.attachAgentToAgency(agencyId, agentCode);
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{agencyId}/agents")
    public ResponseEntity<List<AgentResponseDTO>> getAgentsByAgency(
            @PathVariable("agencyId") Long agencyId
    ) {
        return ResponseEntity.ok(agencyService.findAgentsByAgency(agencyId));
    }

    @DeleteMapping("/{agencyId}/agents/{agentCode}")
    public ResponseEntity<Void> detachAgent(
            @PathVariable("agencyId") Long agencyId,
            @PathVariable("agentCode") String agentCode
    ) {
        agencyService.detachAgentFromAgency(agencyId, agentCode);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{agencyId}/agents")
    public ResponseEntity<Void> detachAgents(
            @PathVariable("agencyId") Long agencyId,
            @RequestBody Set<String> agentCodes
    ) {
        agencyService.detachAgentsFromAgency(agencyId, agentCodes);
        return ResponseEntity.noContent().build();
    }
}
