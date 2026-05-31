package org.example.okanetransfert.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "charge_responses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChargeResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String status;
    private String currency;
    private Long amount;
}