package org.example.okanetransfert.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CashRegisterRequestDTO {

    @NotNull(message = "Date is required")
    private LocalDate date;

    @NotNull(message = "Opening balance is required")
    @PositiveOrZero(message = "Opening balance must be zero or positive")
    private BigDecimal openingBalance;

    @PositiveOrZero(message = "Closing balance must be zero or positive")
    private BigDecimal closingBalance;

    private boolean closed;

    @NotNull(message = "Agent ID is required")
    private String agentCode;

    @NotNull(message = "Agency ID is required")
    private Long agencyId;
}
