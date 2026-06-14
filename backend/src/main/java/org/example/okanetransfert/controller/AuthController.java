package org.example.okanetransfert.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.okanetransfert.dto.request.ClientRegisterRequestDTO;
import org.example.okanetransfert.dto.request.LoginRequestDTO;
import org.example.okanetransfert.dto.request.LogoutRequestDTO;
import org.example.okanetransfert.dto.request.RefreshTokenRequestDTO;
import org.example.okanetransfert.dto.response.AuthTokensResponseDTO;
import org.example.okanetransfert.dto.response.ClientResponseDTO;
import org.example.okanetransfert.dto.response.LoginResponseDTO;
import org.example.okanetransfert.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<?> registerClient(
            @Valid @RequestBody ClientRegisterRequestDTO request
    ) {
        ClientResponseDTO client = authService.registerClient(request);

        return ResponseEntity.ok(Map.of(
                "message", "Registration successful. Please check your email to verify your account.",
                "client", client
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(
            @Valid @RequestBody LoginRequestDTO request
    ) {
        LoginResponseDTO response = authService.login(request);

        return ResponseEntity.ok(response);
    }

    /*@GetMapping("/verify-email")
    public ResponseEntity<?> verifyEmail(@RequestParam String token) {
        authService.verifyEmail(token);

        return ResponseEntity.ok(Map.of(
                "message", "Email verified successfully. You can now log in."
        ));
    }*/
    @GetMapping("/verify-email")
    public ResponseEntity<?> verifyEmail(@RequestParam("token") String token) {
        try {

            authService.verifyEmail(token);

            return ResponseEntity.ok(Map.of(
                    "message", "Email verified successfully. You can now log in."
            ));

        } catch (Exception e) {
            e.printStackTrace();

            return ResponseEntity.status(500).body(Map.of(
                    "message", e.getMessage() != null ? e.getMessage() : "Unknown backend error",
                    "error", e.getClass().getName()
            ));
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthTokensResponseDTO> refreshToken(
            @Valid @RequestBody RefreshTokenRequestDTO request
    ) {
        AuthTokensResponseDTO response = authService.refreshToken(request);

        return ResponseEntity.ok(response);
    }
    @GetMapping("/ping")
    public ResponseEntity<?> ping() {
        System.out.println("AUTH CONTROLLER PING HIT");

        return ResponseEntity.ok(Map.of(
                "message", "auth controller works"
        ));
    }

    @GetMapping("/verify-email-test")
    public ResponseEntity<?> verifyEmailTest(@RequestParam("token") String token) {
        System.out.println("VERIFY EMAIL TEST HIT");
        System.out.println("TOKEN = " + token);

        return ResponseEntity.ok(Map.of(
                "message", "token received",
                "token", token
        ));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            @Valid @RequestBody LogoutRequestDTO request
    ) {
        authService.logout(request);

        return ResponseEntity.ok(Map.of(
                "message", "Logged out successfully"
        ));
    }
}