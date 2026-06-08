package org.example.okanetransfert.controller;

import jakarta.validation.Valid;
import org.example.okanetransfert.dto.request.UpdateUserRequestDTO;
import org.example.okanetransfert.dto.response.ClientResponseDTO;
import org.example.okanetransfert.security.CustomUserDetails;
import org.example.okanetransfert.service.ClientService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(
            ClientService clientService
    ) {
        this.clientService = clientService;
    }

    //Get client by id.
    @GetMapping("/me")
    public ClientResponseDTO getClientById(
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        Long clientId = clientService.getCurrentClientId(currentUser);
        return clientService.getClientById(clientId);
    }

    // GET ALL CLIENTS (FOR TRANSFER MODULE)
    @GetMapping
    public List<ClientResponseDTO> getAllClients() {
        return clientService.getAllClients();
    }

    // Update client profile.

    @PutMapping("/me/profile")
    public ClientResponseDTO updateClientProfile(
            @AuthenticationPrincipal CustomUserDetails currentUser ,
            @Valid @RequestBody UpdateUserRequestDTO request
    ) {
        Long clientId = clientService.getCurrentClientId(currentUser);
        return clientService.updateClientProfile(clientId, request);
    }

}
