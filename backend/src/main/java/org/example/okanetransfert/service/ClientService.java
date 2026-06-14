package org.example.okanetransfert.service;

import org.example.okanetransfert.dto.request.UpdateUserRequestDTO;
import org.example.okanetransfert.dto.response.ClientResponseDTO;
import org.example.okanetransfert.security.CustomUserDetails;

import java.util.List;

public interface ClientService {


    ClientResponseDTO getClientById(Long id);

    Long getCurrentClientId(CustomUserDetails currentUser);

    ClientResponseDTO updateClientProfile(Long id, UpdateUserRequestDTO request);

    List<ClientResponseDTO> getAllClients();

}
