package org.example.okanetransfert.services.interfaces;

import org.example.okanetransfert.dto.request.ClientRegisterRequestDTO;
import org.example.okanetransfert.dto.request.UpdateUserRequestDTO;
import org.example.okanetransfert.dto.response.ClientResponseDTO;

public interface ClientService {


    ClientResponseDTO getClientById(Long id);

    ClientResponseDTO updateClientProfile(Long id, UpdateUserRequestDTO request);
}
