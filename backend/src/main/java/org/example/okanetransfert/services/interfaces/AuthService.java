package org.example.okanetransfert.services.interfaces;

import org.example.okanetransfert.dto.request.ClientRegisterRequestDTO;
import org.example.okanetransfert.dto.request.LoginRequestDTO;
import org.example.okanetransfert.dto.response.ClientResponseDTO;
import org.example.okanetransfert.dto.response.LoginResponseDTO;

public interface AuthService {

    ClientResponseDTO registerClient(ClientRegisterRequestDTO request);

    LoginResponseDTO login(LoginRequestDTO request);

    void logout();
}
