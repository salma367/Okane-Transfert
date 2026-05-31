package org.example.okanetransfert.service.interfaces;

import org.example.okanetransfert.dto.request.NotificationRequestDTO;
import org.example.okanetransfert.dto.response.NotificationResponseDTO;

import java.util.List;

public interface NotificationService {

    NotificationResponseDTO sendNotification(NotificationRequestDTO dto);

    List<NotificationResponseDTO> getByTransfer(Long transferId);

    List<NotificationResponseDTO> getAll();
}