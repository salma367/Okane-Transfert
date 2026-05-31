package org.example.okanetransfert.dto.response;


import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
public class JournalAuditResponseDTO {

    private Long id;
    private String action;
    private String detail;
    private LocalDateTime timeStamp;

    private Long agencyId;
    private String agentCode;
    private Long transferId;
}
