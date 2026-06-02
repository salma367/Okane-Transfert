package org.example.okanetransfert.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
public class JournalAuditRequestDTO {

    @NotBlank
    private String action;

    @NotBlank
    private String detail;

    @NotNull
    private Long agencyId;

    @NotNull
    private String agentCode;

    private Long transferId;
}
