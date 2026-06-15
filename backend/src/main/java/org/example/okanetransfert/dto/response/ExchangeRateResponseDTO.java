package org.example.okanetransfert.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExchangeRateResponseDTO {

    private Long id;

    private String currencyFrom;

    private String currencyTo;

    private BigDecimal rate;

    private LocalDateTime updatedAt;
}
