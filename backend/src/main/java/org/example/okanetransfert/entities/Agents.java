package org.example.okanetransfert.entities;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class Agents extends Users{
    private Long agentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agency_id")
    private Agencies agency;

    @OneToMany(mappedBy = agent)
    private List<CashRegister> CashRegisters;
}
