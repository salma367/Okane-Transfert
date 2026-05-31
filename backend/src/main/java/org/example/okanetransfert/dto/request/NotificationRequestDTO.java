package org.example.okanetransfert.dto.request;


import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
public class NotificationRequestDTO {

    @NotNull
    private Long transferId;

    @NotNull
    private String channel;

    @NotNull
    private String type;

    @NotBlank
    private String message;
}
