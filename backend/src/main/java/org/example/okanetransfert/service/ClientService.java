package org.example.okanetransfert.service;

import org.example.okanetransfert.dto.request.UpdateUserRequestDTO;
import org.example.okanetransfert.dto.response.ClientResponseDTO;

public interface ClientService {


    ClientResponseDTO getClientById(Long id);

    ClientResponseDTO updateClientProfile(Long id, UpdateUserRequestDTO request);
}
