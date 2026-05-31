package org.example.okanetransfert.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PricingGridRequestDTO {

    @NotNull
    private Long corridorId;

    @PositiveOrZero
    private double amountMin;

    @Positive
    private double amountMax;

    @PositiveOrZero
    private double fixedCost;

    @PositiveOrZero
    private double percentageFee;

    @PositiveOrZero
    private double agencyShare;
}
