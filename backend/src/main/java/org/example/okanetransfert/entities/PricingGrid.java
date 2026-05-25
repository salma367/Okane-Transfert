package org.example.okanetransfert.entities;

import jakarta.persistence.*;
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


    private double amountMin;
    private double amountMax;
    private double fixedCost;
    private double percentageFee;
    private double agencyShare;

    @ManyToOne
    @JoinColumn(name = "corridor_id")
    private Corridor corridor;

    public double calculateCosts(){
        return 0;
    }


}
