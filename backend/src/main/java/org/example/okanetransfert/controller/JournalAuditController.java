package org.example.okanetransfert.controller;

import jakarta.validation.Valid;
import org.example.okanetransfert.dto.request.JournalAuditRequestDTO;
import org.example.okanetransfert.dto.response.JournalAuditResponseDTO;
import org.example.okanetransfert.service.JournalAuditService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audits")
public class JournalAuditController {

    private final JournalAuditService auditService;

    public JournalAuditController(
            JournalAuditService auditService
    ) {
        this.auditService = auditService;
    }

    @PostMapping
    public ResponseEntity<JournalAuditResponseDTO> createAudit(
            @Valid @RequestBody JournalAuditRequestDTO dto
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(auditService.createAudit(dto));
    }

    @GetMapping
    public ResponseEntity<List<JournalAuditResponseDTO>> getAll() {
        return ResponseEntity.ok(auditService.getAll());
    }

    @GetMapping("/agency/{agencyId}")
    public ResponseEntity<List<JournalAuditResponseDTO>> getByAgency(
            @PathVariable("agencyId") Long agencyId
    ) {
        return ResponseEntity.ok(
                auditService.getByAgency(agencyId)
        );
    }

    @GetMapping("/agent/{agentId}")
    public ResponseEntity<List<JournalAuditResponseDTO>> getByAgent(
            @PathVariable("agentId") Long agentId
    ) {
        return ResponseEntity.ok(
                auditService.getByAgent(agentId)
        );
    }

    @GetMapping("/transfer/{transferId}")
    public ResponseEntity<List<JournalAuditResponseDTO>> getByTransfer(
            @PathVariable("transferId") Long transferId
    ) {
        return ResponseEntity.ok(
                auditService.getByTransfer(transferId)
        );
    }
}
