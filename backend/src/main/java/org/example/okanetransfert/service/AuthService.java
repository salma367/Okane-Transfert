package org.example.okanetransfert.service;

import org.example.okanetransfert.dto.request.ClientRegisterRequestDTO;
import org.example.okanetransfert.dto.request.LoginRequestDTO;
import org.example.okanetransfert.dto.request.LogoutRequestDTO;
import org.example.okanetransfert.dto.request.RefreshTokenRequestDTO;
import org.example.okanetransfert.dto.response.AuthTokensResponseDTO;
import org.example.okanetransfert.dto.response.ClientResponseDTO;
import org.example.okanetransfert.dto.response.LoginResponseDTO;

public interface AuthService {

    ClientResponseDTO registerClient(ClientRegisterRequestDTO request);

    LoginResponseDTO login(LoginRequestDTO request);

    AuthTokensResponseDTO refreshToken(RefreshTokenRequestDTO request);

    void verifyEmail(String token);

    void logout(LogoutRequestDTO request);
}
