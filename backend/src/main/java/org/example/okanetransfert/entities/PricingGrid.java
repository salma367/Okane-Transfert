package org.example.okanetransfert.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name="pricing_grid")
public class PricingGrid {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @DecimalMin(value = "0.0", inclusive = true) //empêcher les valeurs négatives.
    private double amountMin;

    @DecimalMin(value = "0.0", inclusive = true)
    private double amountMax;

    @DecimalMin(value = "0.0", inclusive = true)
    private double fixedCost;

    @DecimalMin(value = "0.0", inclusive = true)
    private double percentageFee;

    @DecimalMin(value = "0.0", inclusive = true)
    private double agencyShare;

    @NotNull()
    @ManyToOne
    @JoinColumn(name = "corridor_id")
    private Corridor corridor;

    public double calculateCosts(){
        return 0;
    }


}
