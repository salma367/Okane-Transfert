package org.example.okanetransfert.dtos.transfer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransferPaymentDTO {

    @NotBlank(message = "Payout code is required")
    @Size(min = 8, max = 8,
            message = "Payout code must contain exactly 8 characters")
    private String payoutCode;
}

