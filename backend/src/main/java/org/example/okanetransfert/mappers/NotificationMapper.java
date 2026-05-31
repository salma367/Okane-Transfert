package org.example.okanetransfert.mappers;

import org.example.okanetransfert.dto.request.NotificationRequestDTO;
import org.example.okanetransfert.dto.response.NotificationResponseDTO;
import org.example.okanetransfert.entities.*;
import org.example.okanetransfert.enums.NotificationChannel;
import org.example.okanetransfert.enums.NotificationType;

public class NotificationMapper {

    public static Notification toEntity(NotificationRequestDTO dto, Transfer transfer) {

        Notification n = new Notification();
        n.setMessage(dto.getMessage());
        n.setChannel(NotificationChannel.valueOf(dto.getChannel()));
        n.setType(NotificationType.valueOf(dto.getType()));
        n.setTransfer(transfer);

        return n;
    }

    public static NotificationResponseDTO toDTO(Notification n) {

        NotificationResponseDTO dto = new NotificationResponseDTO();

        dto.setId(n.getId());
        dto.setMessage(n.getMessage());
        dto.setChannel(n.getChannel().name());
        dto.setType(n.getType().name());
        dto.setSentAt(n.getSentAt());

        if (n.getTransfer() != null)
            dto.setTransferId(n.getTransfer().getId());

        return dto;
    }
}