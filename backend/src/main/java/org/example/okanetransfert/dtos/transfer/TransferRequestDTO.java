package org.example.okanetransfert.dtos.transfer;

import lombok.*;
import org.example.okanetransfert.enums.PayoutMethod;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransferRequestDTO {

    private double sentAmount;

    private Long sendingCurrencyId;

    private Long receivedCurrencyId;

    private Long senderId;

    private Long beneficiaryId;

    private Long agentId;

    private Long pricingGridId;

    private PayoutMethod payoutMethod;
}

