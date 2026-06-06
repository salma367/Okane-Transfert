
package org.example.okanetransfert.controller;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.example.okanetransfert.dto.request.CashRegisterMouvementRequestDTO;
import org.example.okanetransfert.dto.response.CashRegisterMouvementResponseDTO;
import org.example.okanetransfert.service.CashRegisterMovementService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/agents/{agentCode}/cash-registers/{cashRegisterId}/movements")
@Validated
public class CashRegisterMovementController {

    private static final Logger log = LoggerFactory.getLogger(CashRegisterMovementController.class);
    private final CashRegisterMovementService movementService;

    public CashRegisterMovementController(CashRegisterMovementService movementService) {
        this.movementService = movementService;
    }

    // ─── ENDPOINTS ───────────────────────────────────────────────────────────

    @PostMapping
    public ResponseEntity<CashRegisterMouvementResponseDTO> addMovement(
            @PathVariable @NotBlank String agentCode,
            @PathVariable @Positive(message = "cashRegisterId doit être positif") Long cashRegisterId,
            @Valid @RequestBody CashRegisterMouvementRequestDTO dto) {

        log.info("Agent {} demande ajout mouvement sur caisse id={}: amount={} type={}",
                agentCode, cashRegisterId, dto.getAmount(), dto.getType());

        // garantir cohérence entre path et body
        if (dto.getCashRegisterId() == null || !dto.getCashRegisterId().equals(cashRegisterId)) {
            log.debug("Override cashRegisterId du body par le pathVariable: {} -> {}",
                    dto.getCashRegisterId(), cashRegisterId);
            dto.setCashRegisterId(cashRegisterId);
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(movementService.add(dto));
    }

    @GetMapping
    public ResponseEntity<List<CashRegisterMouvementResponseDTO>> getByCashRegister(
            @PathVariable @NotBlank String agentCode,
            @PathVariable @Positive(message = "cashRegisterId doit être positif") Long cashRegisterId) {

        log.debug("Agent {} récupère mouvements pour caisse id={}", agentCode, cashRegisterId);
        return ResponseEntity.ok(movementService.getByCashRegisterId(cashRegisterId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CashRegisterMouvementResponseDTO> getById(
            @PathVariable @NotBlank String agentCode,
            @PathVariable @Positive(message = "cashRegisterId doit être positif") Long cashRegisterId,
            @PathVariable @Positive(message = "id doit être positif") Long id) {

        log.debug("Agent {} récupère mouvement id={} pour caisse id={}", agentCode, id, cashRegisterId);
        return ResponseEntity.ok(movementService.getById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable @NotBlank String agentCode,
            @PathVariable @Positive(message = "cashRegisterId doit être positif") Long cashRegisterId,
            @PathVariable @Positive(message = "id doit être positif") Long id) {

        log.info("Agent {} supprime mouvement id={} pour caisse id={}", agentCode, id, cashRegisterId);
        movementService.delete(id);
        return ResponseEntity.noContent().build();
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

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleUnexpected(Exception ex) {
        log.error("Erreur inattendue: {}", ex.getMessage(), ex);
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Une erreur interne est survenue");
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
