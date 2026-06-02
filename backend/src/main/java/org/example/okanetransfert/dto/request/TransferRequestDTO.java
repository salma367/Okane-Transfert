package org.example.okanetransfert.dto.request;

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

    // A suppprimer car lorsque l'agent se connecte ses infos sont automatiquement sauvegardé
    //Pour la securite du projet il ne faut pas laisser la possibilité au front de choisir l'id de l'agent
    //l'agent connecté sera automatiquement en charge du transfert effectué
//    @NotNull(message = "Agent is required")
//    private Long agentId;

    @NotNull(message = "Pricing grid is required")
    private Long pricingGridId;

    @NotNull(message = "Payout method is required")
    private PayoutMethod payoutMethod;
}

