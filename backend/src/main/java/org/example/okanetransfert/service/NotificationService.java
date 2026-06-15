package org.example.okanetransfert.service;

import org.example.okanetransfert.dto.request.NotificationRequestDTO;
import org.example.okanetransfert.dto.response.NotificationResponseDTO;
import org.example.okanetransfert.security.CustomUserDetails;


import java.util.List;

public interface NotificationService {

    NotificationResponseDTO sendNotification(NotificationRequestDTO dto);

    List<NotificationResponseDTO> getByTransfer(Long transferId);

    List<NotificationResponseDTO> getAll();
    List<NotificationResponseDTO> getNotificationsByUser(CustomUserDetails currentUser);

}