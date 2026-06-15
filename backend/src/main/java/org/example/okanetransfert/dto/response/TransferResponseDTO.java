package org.example.okanetransfert.dto.response;

import lombok.*;
import org.example.okanetransfert.enums.PayoutMethod;
import org.example.okanetransfert.enums.TransferStatus;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransferResponseDTO {

    private Long id;
    private String payoutCode;

    private double sentAmount;
    private double receivedAmount;
    private double cost;
    private double appliedRate;

    private String sendingCurrency;
    private String receivedCurrency;

    private TransferStatus status;
    private PayoutMethod payoutMethod;

    private LocalDateTime createdAt;
    private LocalDateTime expiredAt;
    private LocalDateTime paidAt;

    private String senderName;
    private String senderCin;
    private String beneficiaryName;
    private String beneficiaryCin;
    private String agentName;
    private String corridorLabel;
}
