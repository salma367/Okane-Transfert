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
@Table(name = "agents")
public class Agent extends User {
    @Column(unique = true, nullable = false)
    private String agentCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agency_id")
    private Agency agency;
    @OneToMany(mappedBy = "agent")
    private List<CashRegister> cashRegisters;

    @OneToOne(mappedBy="performedBy")
    private JournalAudit audit;

}