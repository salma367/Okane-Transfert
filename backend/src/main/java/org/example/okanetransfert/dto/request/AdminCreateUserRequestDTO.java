package org.example.okanetransfert.dto.request;

import jakarta.validation.constraints.NotNull;
import org.example.okanetransfert.enums.RoleUser;
import lombok.*;

@Getter
@Setter

public class AdminCreateUserRequestDTO extends BaseUserRequestDTO {
    @NotNull(message = "Role is required")
    private RoleUser role;


    //Required only if role = AGENT

    private String agentCode;

    private Long agencyId;

    private Boolean status;

    // Required only if role = CLIENT

    private String cin;


}
