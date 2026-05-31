package org.example.okanetransfert.dto.request;

import jakarta.validation.constraints.Email;
import lombok.*;

@Getter
@Setter

public class UpdateUserRequestDTO {
    private String firstName;

    private String lastName;

    @Email(message = "Email must be valid")
    private String email;

    private String phoneNumber;

    private Boolean status;

    // Optional, only useful for Agent
    private String agentCode;

    private Long agencyId;

    //Optional, only useful for Client

    private String cin;
}
