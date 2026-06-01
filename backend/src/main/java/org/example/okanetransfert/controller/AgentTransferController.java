package org.example.okanetransfert.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.okanetransfert.dto.request.TransferRequestDTO;
import org.example.okanetransfert.dto.response.TransferResponseDTO;
import org.example.okanetransfert.service.TransferService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/agents/transfers")
@RequiredArgsConstructor
public class AgentTransferController {

    private final TransferService transferService;

    @PostMapping
    public TransferResponseDTO createTransfer(
            @Valid @RequestBody TransferRequestDTO request
    ) {
        return transferService.createTransfer(request);
    }

    @GetMapping
    public List<TransferResponseDTO> getAllTransfers() {
        return transferService.getAll();
    }

    @GetMapping("/code/{payoutCode}")
    public TransferResponseDTO getTransferByCode(
            @PathVariable("payoutCode") String payoutCode
    ) {
        return transferService.getByCode(payoutCode);
    }

    @GetMapping("/agent/{agentId}")
    public List<TransferResponseDTO> getTransfersByAgent(
            @PathVariable("agentId") Long agentId
    ) {
        return transferService.getByAgent(agentId);
    }

    @PatchMapping("/{transferId}/cancel")
    public TransferResponseDTO cancelTransfer(
            @PathVariable("transferId") Long transferId
    ) {
        return transferService.cancelTransfer(transferId);
    }

    @PatchMapping("/pay/{payoutCode}")
    public TransferResponseDTO payTransfer(
            @PathVariable("payoutCode") String payoutCode
    ) {
        return transferService.payTransfer(payoutCode);
    }
}
