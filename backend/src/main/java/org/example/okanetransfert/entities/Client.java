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
@Table(name="clients")
public class Client extends User {
    private String cin;

    @OneToMany(mappedBy = "sender")
    private List<Transfer> sentTransfers = new ArrayList<>();

    @OneToMany(mappedBy = "beneficiary")
    private List<Transfer> receivedTransfers = new ArrayList<>();
}
