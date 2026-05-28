package org.example.okanetransfert.dtos.transfer;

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

    private String sendingCurrency;
    private String receivedCurrency;

    private TransferStatus status;
    private PayoutMethod payoutMethod;

    private LocalDateTime createdAt;
    private LocalDateTime expiredAt;

    private String senderName;
    private String beneficiaryName;
    private String agentName;
}