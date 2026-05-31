package org.example.okanetransfert.dtos.transfer;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;
import org.example.okanetransfert.enums.PayoutMethod;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransferRequestDTO {

    @Positive(message = "Transfer amount must be greater than 0")
    private double sentAmount;

    @NotNull(message = "Sending currency is required")
    private Long sendingCurrencyId;

    @NotNull(message = "Receiving currency is required")
    private Long receivedCurrencyId;

    @NotNull(message = "Sender is required")
    private Long senderId;

    @NotNull(message = "Beneficiary is required")
    private Long beneficiaryId;

    @NotNull(message = "Agent is required")
    private Long agentId;

    @NotNull(message = "Pricing grid is required")
    private Long pricingGridId;

    @NotNull(message = "Payout method is required")
    private PayoutMethod payoutMethod;
}

