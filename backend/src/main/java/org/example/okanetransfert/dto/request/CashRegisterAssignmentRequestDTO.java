package org.example.okanetransfert.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CashRegisterAssignmentRequestDTO {

    private Long id;
    private Boolean active;
    private String agentCode;
}
