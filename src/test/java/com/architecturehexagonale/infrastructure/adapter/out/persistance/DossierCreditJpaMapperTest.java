package com.architecturehexagonale.infrastructure.adapter.out.persistance;

import com.architecturehexagonale.domain.DossierCredit;
import com.architecturehexagonale.domain.StatutDossier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DossierCreditJpaMapperTest {

    @Test
    void mapperDossierCreditEnCoursEntityVertDomain(){

        DossierCreditJpaEntity dossierEntity= new DossierCreditJpaEntity(1L, StatutDossier.EN_COURS);

        DossierCreditJpaMapper mapper = new DossierCreditJpaMapper();

        DossierCredit dossierCredit = mapper.toDomain(dossierEntity);

        assertEquals(1L, dossierCredit.getId());
        assertEquals(StatutDossier.EN_COURS, dossierCredit.getStatut());

    }

    @Test
    void devraitReconstituerUnDossierClotureDepuisJpa() {

        DossierCreditJpaEntity entity =
                new DossierCreditJpaEntity(
                        1L,
                        StatutDossier.CLOTURE
                );

        DossierCreditJpaMapper mapper =
                new DossierCreditJpaMapper();

        DossierCredit dossier = mapper.toDomain(entity);

        assertEquals(1L, dossier.getId());
        assertEquals(StatutDossier.CLOTURE, dossier.getStatut());
    }


    @Test
    void mapperDossierCreditDomainVertEntity(){

        DossierCredit dossierCredit= new DossierCredit(1L);

        DossierCreditJpaMapper mapper = new DossierCreditJpaMapper();

        DossierCreditJpaEntity entity= mapper.toEntity(dossierCredit);

        assertEquals(1L, entity.getId());
        assertEquals(StatutDossier.EN_COURS, entity.getStatutDossier());


    }

    @Test
    void mapperDossierCreditCloturerDomainVertEntity(){

        DossierCredit dossierCredit= new DossierCredit(1L);

        dossierCredit.cloturer();

        DossierCreditJpaMapper mapper = new DossierCreditJpaMapper();

        DossierCreditJpaEntity entity= mapper.toEntity(dossierCredit);

        assertEquals(1L, entity.getId());
        assertEquals(StatutDossier.CLOTURE, entity.getStatutDossier());


    }

}
