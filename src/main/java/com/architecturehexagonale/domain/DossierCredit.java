package com.architecturehexagonale.domain;

public class DossierCredit {

    private final Long id;
    private StatutDossier statut;

    public static DossierCredit reconstituer(Long id, StatutDossier statut){
        return new DossierCredit(id,statut);
    };

    private DossierCredit(Long id,StatutDossier statut) {
        if(id==null || id<=0)
            throw new IllegalArgumentException("id invalide");
        if(statut==null)
            throw new IllegalArgumentException("statut ne doit pas etre null");

        this.id = id;
        this.statut = statut;
    }

    public DossierCredit(Long id) {
        this(id, StatutDossier.EN_COURS);
    }

    public void cloturer() {
        if (statut == StatutDossier.CLOTURE) {
            throw new IllegalStateException(
                    "Le dossier est deja cloture"
            );
        }

        this.statut = StatutDossier.CLOTURE;
    }

    public Long getId() {
        return id;
    }

    public StatutDossier getStatut() {
        return statut;
    }
}