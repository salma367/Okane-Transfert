package org.example.okanetransfert.dto.response;

import lombok.*;


@Getter
@Setter

public class AgentResponseDTO extends UserResponseDTO {
    private String agentCode;
    private Long agencyId;
    private String agencyName;
    private Boolean agencyActive;
}
