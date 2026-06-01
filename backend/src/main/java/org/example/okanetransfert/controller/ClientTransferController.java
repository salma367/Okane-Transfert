package org.example.okanetransfert.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.okanetransfert.dto.request.TransferRequestDTO;
import org.example.okanetransfert.dto.response.TransferResponseDTO;
import org.example.okanetransfert.service.TransferService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
public class ClientTransferController {

    private final TransferService transferService;

    /*
     * Client creates a transfer from their own space.
     */
    @PostMapping("/{clientId}/transfers")
    public TransferResponseDTO createTransferFromClientSpace(
            @PathVariable("clientId") Long clientId,
            @Valid @RequestBody TransferRequestDTO request
    ) {
        /*
         * For now, we trust the senderId inside the DTO.
         * Later, with JWT, we should force request.setSenderId(clientId)
         * or get the connected client id from the token.
         */
        return transferService.createTransfer(request);
    }

    /*
     * Client views transfers they sent.
     */
    @GetMapping("/{clientId}/transfers/sent")
    public List<TransferResponseDTO> getSentTransfers(
            @PathVariable("clientId") Long clientId
    ) {
        return transferService.getBySender(clientId);
    }

    /*
     * Client views transfers where they are the beneficiary.
     */
    @GetMapping("/{clientId}/transfers/received")
    public List<TransferResponseDTO> getReceivedTransfers(
            @PathVariable("clientId") Long clientId
    ) {
        return transferService.getByBeneficiary(clientId);
    }

    /*
     * Client views transfer by payout code.
     */
    @GetMapping("/{clientId}/transfers/code/{payoutCode}")
    public TransferResponseDTO getTransferByCode(
            @PathVariable("clientId") Long clientId,
            @PathVariable("payoutCode") String payoutCode
    ) {
        return transferService.getByCode(payoutCode);
    }

    /*
     * Client cancels a pending transfer.
     */
    @PatchMapping("/{clientId}/transfers/{transferId}/cancel")
    public TransferResponseDTO cancelTransfer(
            @PathVariable("clientId") Long clientId,
            @PathVariable("transferId") Long transferId
    ) {
        return transferService.cancelTransfer(transferId);
    }
}