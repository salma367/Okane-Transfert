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

    private Double amountMin;

    private Double amountMax;

    private Double fixedCost;

    private Double percentageFee;

    private Double agencyShare;
}