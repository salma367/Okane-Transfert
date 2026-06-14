package org.example.okanetransfert.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CorridorResponseDTO {

    private Long id;

    private String sourceCountryName;

    private String destinationCountryName;

    private Boolean active;

    private Double fixedCost;
}
