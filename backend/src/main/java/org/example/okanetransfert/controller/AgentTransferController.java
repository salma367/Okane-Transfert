package org.example.okanetransfert.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.okanetransfert.dto.request.TransferRequestDTO;
import org.example.okanetransfert.dto.response.TransferReceiptDTO;
import org.example.okanetransfert.dto.response.TransferResponseDTO;
import org.example.okanetransfert.service.TransferService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/agents/transfers")
@RequiredArgsConstructor
public class AgentTransferController {

    private final TransferService transferService;
    // agent create the transfert , later in transfert service the agent id should be filled automatically by the one creating the transfert

    @GetMapping("/{payoutCode}/receipt")
    public TransferReceiptDTO getReceipt(
            @PathVariable String payoutCode
    ) {
        return transferService.getReceipt(payoutCode);
    }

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
    // get the transfert by the payout code
    @GetMapping("/code/{payoutCode}")
    public TransferResponseDTO getTransferByCode(
            @PathVariable("payoutCode") String payoutCode
    ) {
        return transferService.getByCode(payoutCode);
    }

//    @GetMapping("/agent/{agentId}")
//    public List<TransferResponseDTO> getTransfersByAgent(
//            @PathVariable("agentId") Long agentId
//    ) {
//        return transferService.getByAgent(agentId);
//    }
    // cancel only if the status is not paid
    // same as payment, we should know who can actually cancel the transfer
    @PatchMapping("/{transferId}/cancel")
    public TransferResponseDTO cancelTransfer(
            @PathVariable("transferId") Long transferId
    ) {
        return transferService.cancelTransfer(transferId);
    }
    // pay only if the status is not canceled this is good
    //should verify if an agent can pay a transfer that is not made to his agency
    //actually idk if we controll this asln or not
    //should all agents receive all transfers? another point to fix
    //i guess we should specify the agency where sending to money to when making a transfer
    @PatchMapping("/pay/{payoutCode}")
    public TransferResponseDTO payTransfer(
            @PathVariable("payoutCode") String payoutCode
    ) {
        return transferService.payTransfer(payoutCode);
    }
}
//all tested