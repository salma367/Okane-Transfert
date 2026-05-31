package org.example.okanetransfert.dto.response;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
public class NotificationResponseDTO {

    private Long id;
    private String channel;
    private String type;
    private String message;
    private LocalDateTime sentAt;
    private Long transferId;
}