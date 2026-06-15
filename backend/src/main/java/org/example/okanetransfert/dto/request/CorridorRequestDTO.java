package org.example.okanetransfert.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CorridorRequestDTO {

    @NotNull
    private Long sourceCountryId;

    @NotNull
    private Long destinationCountryId;

    @NotNull(message = "Active flag is required")
    private Boolean active;

    private Double fixedCost;
}
