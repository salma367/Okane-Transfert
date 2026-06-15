package org.example.okanetransfert.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name="corridors")
public class Corridor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @NotNull(message = "Le pays source est obligatoire")
    @ManyToOne
    @JoinColumn(name = "source_country_id", nullable = false)
    private Country sourceCountry;

    @NotNull(message = "Le pays destination est obligatoire")
    @ManyToOne
    @JoinColumn(name = "destination_country_id", nullable = false)
    private Country destinationCountry;


    @Column(nullable = false)
    private boolean active;

    @Column(nullable = false)
    private double fixedCost;

}
