package org.example.okanetransfert.dto.request;

import jakarta.validation.constraints.NotBlank;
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

    @NotBlank(message = "Sender CIN is required")
    private String senderCin;

    @NotBlank(message = "Beneficiary CIN is required")
    private String beneficiaryCin;

    @NotNull(message = "Corridor is required")
    private Long corridorId;

    @NotNull(message = "Payout method is required")
    private PayoutMethod payoutMethod;
}
