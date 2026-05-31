package org.example.okanetransfert.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter

public class ClientRegisterRequestDTO extends BaseUserRequestDTO {
    @NotBlank(message = "CIN is required")
    private String cin;
}
