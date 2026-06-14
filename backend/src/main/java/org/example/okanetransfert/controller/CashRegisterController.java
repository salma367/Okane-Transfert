package org.example.okanetransfert.controller;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import org.example.okanetransfert.dto.request.CashRegisterRequestDTO;
import org.example.okanetransfert.dto.response.CashRegisterMouvementResponseDTO;
import org.example.okanetransfert.dto.response.CashRegisterResponseDTO;
import org.example.okanetransfert.service.CashRegisterMovementService;
import org.example.okanetransfert.service.CashRegisterService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/cash-registers")
@Validated
public class CashRegisterController {

    private static final Logger log = LoggerFactory.getLogger(CashRegisterController.class);

    private final CashRegisterService cashRegisterService;
    private final CashRegisterMovementService cashRegisterMovementService;

    public CashRegisterController(
            CashRegisterService cashRegisterService,
            CashRegisterMovementService cashRegisterMovementService
    ) {
        this.cashRegisterService = cashRegisterService;
        this.cashRegisterMovementService = cashRegisterMovementService;
    }

    // ─── CRUD ────────────────────────────────────────────────────────────────

    @PostMapping
    public ResponseEntity<CashRegisterResponseDTO> create(
            @Valid @RequestBody CashRegisterRequestDTO dto) {
        log.info("Création d'une caisse pour agentCode={} agencyId={}", dto.getAgentCode(), dto.getAgencyId());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(cashRegisterService.create(dto));
    }

    @GetMapping
    public ResponseEntity<List<CashRegisterResponseDTO>> findAll() {
        log.debug("Recuperation de toutes les caisses");
        return ResponseEntity.ok(cashRegisterService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CashRegisterResponseDTO> getById(@PathVariable("id") Long id) {
        log.debug("Récupération caisse id={}", id);
        return ResponseEntity.ok(cashRegisterService.getById(id));
    }

    @GetMapping("/agent/{agentCode}")
    public ResponseEntity<List<CashRegisterResponseDTO>> findByAgentCode(
            @PathVariable("agentCode") String agentCode) {
        log.debug("Récupération caisses pour agentCode={}", agentCode);
        return ResponseEntity.ok(cashRegisterService.findByAgentId(agentCode));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CashRegisterResponseDTO> update(
            @PathVariable("id") Long id,
            @Valid @RequestBody CashRegisterRequestDTO dto) {
        log.info("Mise à jour caisse id={}", id);
        return ResponseEntity.ok(cashRegisterService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        log.info("Suppression caisse id={}", id);
        cashRegisterService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ─── MÉTIER ──────────────────────────────────────────────────────────────

    @PostMapping("/{id}/close")
    public ResponseEntity<CashRegisterResponseDTO> close(@PathVariable("id") Long id) {
        log.info("Fermeture caisse id={}", id);
        return ResponseEntity.ok(cashRegisterService.close(id));
    }

    @PostMapping("/{id}/reopen")
    public ResponseEntity<CashRegisterResponseDTO> reopen(@PathVariable("id") Long id) {
        log.info("Réouverture caisse id={}", id);
        return ResponseEntity.ok(cashRegisterService.reopen(id));
    }

    @GetMapping("/{id}/balance")
    public ResponseEntity<BigDecimal> getBalance(@PathVariable("id") Long id) {
        log.debug("Calcul solde caisse id={}", id);
        return ResponseEntity.ok(cashRegisterService.calculateBalance(id));
    }

    @GetMapping("/{id}/movements")
    public ResponseEntity<List<CashRegisterMouvementResponseDTO>> getMovements(@PathVariable("id") Long id) {
        log.debug("Recuperation mouvements caisse id={}", id);
        return ResponseEntity.ok(cashRegisterMovementService.getByCashRegisterId(id));
    }

    // ─── GESTION DES EXCEPTIONS ──────────────────────────────────────────────

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(EntityNotFoundException ex) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalState(IllegalStateException ex) {
        return buildErrorResponse(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>> handleConstraintViolation(ConstraintViolationException ex) {
        String errors = ex.getConstraintViolations().stream()
                .map(cv -> cv.getPropertyPath() + ": " + cv.getMessage())
                .collect(Collectors.joining(", "));
        log.debug("Validation violation: {}", errors);
        return buildErrorResponse(HttpStatus.BAD_REQUEST, errors);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        String errors = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return buildErrorResponse(HttpStatus.BAD_REQUEST, errors);
    }

    private ResponseEntity<Map<String, Object>> buildErrorResponse(HttpStatus status, String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }
}
