package org.example.okanetransfert.dtos;


import java.time.LocalDateTime;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
public class JournalAuditDTO {

    private Long id;

    private String action;

    private String detail;

    private LocalDateTime timeStamp;

    private Long transferId;

    private String agentId;

    private Long agencyId;


    //getters setters
}
