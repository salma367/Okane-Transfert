package org.example.okanetransfert.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.okanetransfert.dto.request.ChangePasswordRequestDTO;
import org.example.okanetransfert.security.CustomUserDetails;
import org.example.okanetransfert.service.AccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/account")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PutMapping("/change-password")
    public ResponseEntity<?> changePassword(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody ChangePasswordRequestDTO request
    ) {
        accountService.changePassword(currentUser, request);

        return ResponseEntity.ok(Map.of(
                "message", "Password changed successfully. Please log in again."
        ));
    }
}