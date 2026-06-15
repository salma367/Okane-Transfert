package org.example.okanetransfert.controller;

import io.swagger.v3.oas.annotations.parameters.RequestBody;
import jakarta.validation.Valid;
import org.example.okanetransfert.dto.request.NotificationRequestDTO;
import org.example.okanetransfert.dto.response.NotificationResponseDTO;
import org.example.okanetransfert.security.CustomUserDetails;
import org.example.okanetransfert.service.NotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;


import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping
    public ResponseEntity<NotificationResponseDTO> sendNotification(
            @Valid @RequestBody NotificationRequestDTO dto
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(notificationService.sendNotification(dto));
    }

    @GetMapping
    public ResponseEntity<List<NotificationResponseDTO>> getAll() {
        return ResponseEntity.ok(notificationService.getAll());
    }

    @GetMapping("/transfer/{transferId}")
    public ResponseEntity<List<NotificationResponseDTO>> getByTransfer(
            @PathVariable("transferId") Long transferId
    ) {
        return ResponseEntity.ok(
                notificationService.getByTransfer(transferId)
        );
    }

    @GetMapping("/me")
    public ResponseEntity<List<NotificationResponseDTO>> getMyNotifications(
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        return ResponseEntity.ok(
                notificationService.getNotificationsByUser(currentUser)
        );
    }

}