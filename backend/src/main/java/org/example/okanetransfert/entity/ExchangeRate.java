package org.example.okanetransfert.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(
        name = "exchange_rate",
        uniqueConstraints = @UniqueConstraint(columnNames = {"currency_from", "currency_to"})
)
public class ExchangeRate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "currency_from", nullable = false, length = 10)
    @Size(min = 3)
    private String currencyFrom;

    @Column(name = "currency_to", nullable = false, length = 10)
    @Size(min = 3)
    private String currencyTo;

    @Column(nullable = false, precision = 18, scale = 8)
    private BigDecimal rate;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    private void normalizeCodes() {
        if (currencyFrom != null) {
            currencyFrom = currencyFrom.toLowerCase();
        }
        if (currencyTo != null) {
            currencyTo = currencyTo.toLowerCase();
        }
    }
}
