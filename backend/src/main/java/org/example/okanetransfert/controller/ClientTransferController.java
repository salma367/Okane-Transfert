package org.example.okanetransfert.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.okanetransfert.dto.request.TransferRequestDTO;
import org.example.okanetransfert.dto.response.TransferResponseDTO;
import org.example.okanetransfert.enums.RoleUser;
import org.example.okanetransfert.security.CustomUserDetails;
import org.example.okanetransfert.service.ClientService;
import org.example.okanetransfert.service.TransferService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clients/me/transfers")
@RequiredArgsConstructor
public class ClientTransferController {

    private final TransferService transferService;
    private final ClientService clientService;


    /*
     * Client views transfers they sent.
     *
     * GET /api/clients/me/transfers/sent
     */
    @GetMapping("/sent")
    public List<TransferResponseDTO> getSentTransfers(
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        Long clientId = clientService.getCurrentClientId(currentUser);

        return transferService.getBySender(clientId);
    }

    /*
     * Client views transfers where they are the beneficiary.
     *
     * GET /api/clients/me/transfers/received
     */
    @GetMapping("/received")
    public List<TransferResponseDTO> getReceivedTransfers(
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        Long clientId = clientService.getCurrentClientId(currentUser);
        String clientCin = clientService.getClientById(clientId).getCin();

        return transferService.getPaidByBeneficiaryCin(clientCin);
    }




    /*
     * Client views transfer by payout code.
     *
     * GET /api/clients/me/transfers/code/{payoutCode}


    @GetMapping("/code/{payoutCode}")
    public TransferResponseDTO getTransferByCode(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable("payoutCode") String payoutCode
    ) {
        clientService.getCurrentClientId(currentUser);

        return transferService.getByCode(payoutCode);
    }*/// for now it will be commented bcuz idk what s the utility
    //also a client can access any transfert even if ts not theirs just by having the code he may guess it (hackers f had la7da nihahaha )




}
