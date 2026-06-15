package org.example.okanetransfert.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.okanetransfert.dto.request.CashRegisterRequestDTO;
import org.example.okanetransfert.dto.response.CashRegisterResponseDTO;
import org.example.okanetransfert.security.CustomUserDetails;
import org.example.okanetransfert.service.AgentService;
import org.example.okanetransfert.service.CashRegisterService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/agents/cash-registers")
@RequiredArgsConstructor
public class AgentCashRegisterController {

    private final CashRegisterService cashRegisterService;
    private final AgentService agentService;

    @GetMapping("/mine")
    public List<CashRegisterResponseDTO> getMyCashRegisters(
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        Long agentId = agentService.getCurrentAgentId(currentUser);
        return cashRegisterService.findByAgentId(
                agentService.getAgentById(agentId).getAgentCode()
        );
    }

    @PostMapping
    public CashRegisterResponseDTO createCashRegister(
            @Valid @RequestBody CashRegisterRequestDTO request
    ) {
        return cashRegisterService.create(request);
    }

    @GetMapping("/{id}")
    public CashRegisterResponseDTO getCashRegisterById(
            @PathVariable("id") Long id
    ) {
        return cashRegisterService.getById(id);
    }

    @GetMapping("/agent/{agentCode}")
    public List<CashRegisterResponseDTO> getCashRegistersByAgent(
            @PathVariable("agentCode") String agentCode
    ) {
        return cashRegisterService.findByAgentId(agentCode);
    }

    @PutMapping("/{id}")
    public CashRegisterResponseDTO updateCashRegister(
            @PathVariable("id") Long id,
            @Valid @RequestBody CashRegisterRequestDTO request
    ) {
        return cashRegisterService.update(id, request);
    }

    @PatchMapping("/{id}/close")
    public CashRegisterResponseDTO closeCashRegister(
            @PathVariable("id") Long id
    ) {
        return cashRegisterService.close(id);
    }

    @PatchMapping("/{id}/reopen")
    public CashRegisterResponseDTO reopenCashRegister(
            @PathVariable("id") Long id
    ) {
        return cashRegisterService.reopen(id);
    }

    @GetMapping("/{id}/balance")
    public BigDecimal calculateBalance(
            @PathVariable("id") Long id
    ) {
        return cashRegisterService.calculateBalance(id);
    }

    @DeleteMapping("/{id}")
    public void deleteCashRegister(
            @PathVariable("id") Long id
    ) {
        cashRegisterService.delete(id);
    }
}

//all tested