package org.example.okanetransfert.dto.response;

import lombok.*;
import org.example.okanetransfert.enums.MouvementType;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CashRegisterMouvementResponseDTO {
    private Long id;
    private BigDecimal amount;
    private MouvementType type;
    private LocalDate date;
    private Long cashRegisterId;
    private Long transferId;
    private String payoutCode;
    private String senderName;
    private String beneficiaryName;
}
