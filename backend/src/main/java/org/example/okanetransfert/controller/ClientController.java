package org.example.okanetransfert.controller;

import jakarta.validation.Valid;
import org.example.okanetransfert.dto.request.UpdateUserRequestDTO;
import org.example.okanetransfert.dto.response.ClientResponseDTO;
import org.example.okanetransfert.services.interfaces.ClientService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(
            ClientService clientService
    ) {
        this.clientService = clientService;
    }

    /*
     * Get client by id.
     *
     * For now:
     * GET /api/clients/{id}
     *
     * Later with JWT, you can replace this with:
     * GET /api/clients/me
     */
    @GetMapping("/{id}")
    public ClientResponseDTO getClientById(
            @PathVariable Long id
    ) {
        return clientService.getClientById(id);
    }

    /*
     * Update client profile.
     *
     * For now:
     * PUT /api/clients/{id}/profile
     *
     * Later with JWT:
     * PUT /api/clients/me/profile
     */
    @PutMapping("/{id}/profile")
    public ClientResponseDTO updateClientProfile(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequestDTO request
    ) {
        return clientService.updateClientProfile(id, request);
    }
}
