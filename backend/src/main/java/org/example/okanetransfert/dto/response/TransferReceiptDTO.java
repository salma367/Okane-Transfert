package org.example.okanetransfert.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransferReceiptDTO {

    private String        payoutCode;

    private String        senderName;
    private String        senderCin;

    private String        beneficiaryName;
    private String        beneficiaryCin;

    private double        sentAmount;
    private String        sendingCurrency;

    private double        appliedRate;

    private double        receivedAmount;
    private String        receivedCurrency;

    private double        cost;

    private LocalDateTime createdAt;
    private LocalDateTime paidAt;

    private String        agentName;
    private String        corridorLabel;
}
