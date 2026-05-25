package org.example.okanetransfert.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="journal_audit")
public class JournalAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String action;

    private String detail;

    private LocalDateTime timeStamp;


    @ManyToOne
    @JoinColumn(name="transfer_id")
    private Transfer transfer;


    @OneToOne
    @JoinColumn(name="agent_id")
    private Agent performedBy;


    @OneToOne
    @JoinColumn(name="agency_id")
    private Agency agency;


}