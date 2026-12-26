package com.architecturehexagonale.infrastructure.adapter.out.persistance;

import com.architecturehexagonale.domain.DossierCredit;

public class DossierCreditJpaMapper {

    public DossierCredit toDomain(DossierCreditJpaEntity entity) {
        return DossierCredit.reconstituer(entity.getId(),entity.getStatutDossier());
    }

    public DossierCreditJpaEntity toEntity(DossierCredit dossier) {
        return new DossierCreditJpaEntity(dossier.getId(),dossier.getStatut());
    }

}
