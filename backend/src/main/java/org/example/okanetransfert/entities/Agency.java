package org.example.okanetransfert.entities;

import jakarta.persistence.OneToMany;

public class Agency {

    @OneToMany(mappedBy="agency")
    private JournalAudit audit;
}
