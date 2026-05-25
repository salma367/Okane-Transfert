package org.example.okanetransfert.entities;

import jakarta.persistence.*;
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

    @ManyToOne
    @JoinColumn(name = "source_country_id", nullable = false)
    private Country sourceCountry;

    @ManyToOne
    @JoinColumn(name = "destination_country_id", nullable = false)
    private Country destinationCountry;


    @Column(nullable = false)
    private boolean active;

}
