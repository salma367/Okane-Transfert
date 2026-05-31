package org.example.okanetransfert.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PricingGridResponseDTO {

    private Long id;

    private Long corridorId;

    private String sourceCountry;

    private String destinationCountry;

    private double amountMin;

    private double amountMax;

    private double fixedCost;

    private double percentageFee;

    private double agencyShare;
}