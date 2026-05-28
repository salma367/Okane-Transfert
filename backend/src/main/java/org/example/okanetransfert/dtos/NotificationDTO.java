package org.example.okanetransfert.dtos;

import org.example.okanetransfert.enums.NotificationChannel;
import org.example.okanetransfert.enums.NotificationType;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
public class NotificationDTO {

    private Long id;

    private LocalDateTime sentAt;

    private NotificationChannel channel;

    private NotificationType type;

    private String message;

    private Long transferId;


}