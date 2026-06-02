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
    private Double amountMin;

    @Positive
    private Double amountMax;

    @PositiveOrZero
    private Double fixedCost;

    @PositiveOrZero
    private Double percentageFee;

    @PositiveOrZero
    private Double agencyShare;
}
