package org.example.okanetransfert.entities;

import jakarta.persistence.*;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class Clients extends Users {
    private String CIN;

    @OneToMany(mappedBy = "sender")
    private List<Transfers> sentTransfers = new ArrayList<>();

    @OneToMany(mappedBy = "beneficiary")
    private List<Transfers> receivedTransfers = new ArrayList<>();
}
