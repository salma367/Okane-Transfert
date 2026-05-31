package org.example.okanetransfert.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.okanetransfert.dto.request.ClientRegisterRequestDTO;
import org.example.okanetransfert.dto.request.LoginRequestDTO;
import org.example.okanetransfert.dto.response.ClientResponseDTO;
import org.example.okanetransfert.dto.response.LoginResponseDTO;
import org.example.okanetransfert.services.interfaces.AuthService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ClientResponseDTO registerClient(
            @Valid @RequestBody ClientRegisterRequestDTO request
    ) {
        return authService.registerClient(request);
    }

    @PostMapping("/login")
    public LoginResponseDTO login(
            @Valid @RequestBody LoginRequestDTO request
    ) {
        return authService.login(request);
    }

    @PostMapping("/logout")
    public void logout() {
        authService.logout();
    }
}