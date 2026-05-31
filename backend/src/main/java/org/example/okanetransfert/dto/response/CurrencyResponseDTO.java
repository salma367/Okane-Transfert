package org.example.okanetransfert.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CurrencyResponseDTO {

    private Long id;

    private String code;

    private String name;

    private Boolean active;

    private double exchangeRate;
}
