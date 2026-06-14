package org.example.okanetransfert.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.okanetransfert.dto.request.TransferRequestDTO;
import org.example.okanetransfert.dto.response.TransferResponseDTO;
import org.example.okanetransfert.service.TransferService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transfers")
@RequiredArgsConstructor
public class TransferController {

    private final TransferService transferService;

    // CREATE TRANSFER
    @PostMapping
    public TransferResponseDTO createTransfer(
            @Valid @RequestBody TransferRequestDTO dto) {
        return transferService.createTransfer(dto);
    }

    // PAY TRANSFER
    @PostMapping("/pay")
    public TransferResponseDTO payTransfer(
            @RequestParam("payoutCode") String payoutCode) {
        return transferService.payTransfer(payoutCode);
    }

    // CANCEL TRANSFER
    @PutMapping("/{id}/cancel")
    public TransferResponseDTO cancelTransfer(
            @PathVariable("id") Long id) {
        return transferService.cancelTransfer(id);
    }

    // GET BY CODE
    @GetMapping("/code/{payoutCode}")
    public TransferResponseDTO getByCode(
            @PathVariable("payoutCode") String payoutCode
    ) {
        return transferService.getByCode(payoutCode);
    }

    // GET ALL TRANSFERS
    @GetMapping
    public List<TransferResponseDTO> getAll() {
        return transferService.getAll();
    }

    // GET BY AGENT
    @GetMapping("/my-transfers")
    public List<TransferResponseDTO> getMyTransfers() {
        return transferService.getAgentTransfers();
    }

    @GetMapping("/my-client-transfers")
    public List<TransferResponseDTO> getMyClientTransfers() {
        return transferService.getClientTransfers();
    }

    // GET BY SENDER
    @GetMapping("/sender/{senderId}")
    public List<TransferResponseDTO> getBySender(
            @PathVariable("senderId") Long senderId) {
        return transferService.getBySender(senderId);
    }

    // GET BY BENEFICIARY
    @GetMapping("/beneficiary/{beneficiaryId}")
    public List<TransferResponseDTO> getByBeneficiary(
            @PathVariable("beneficiaryId") Long beneficiaryId) {
        return transferService.getByBeneficiary(beneficiaryId);
    }
}