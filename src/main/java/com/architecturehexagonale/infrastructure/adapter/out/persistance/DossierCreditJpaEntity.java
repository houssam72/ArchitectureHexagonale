package com.architecturehexagonale.infrastructure.adapter.out.persistance;

import com.architecturehexagonale.domain.StatutDossier;
import jakarta.persistence.*;

@Entity
@Table(name = "dossier_credit")
public class DossierCreditJpaEntity {

    @Id
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutDossier statutDossier;

    protected DossierCreditJpaEntity() {
    }

    public DossierCreditJpaEntity(Long id, StatutDossier statutDossier) {
        this.id = id;
        this.statutDossier = statutDossier;
    }

    public Long getId() {
        return id;
    }

    public StatutDossier getStatutDossier() {
        return statutDossier;
    }
}
