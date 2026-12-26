package com.architecturehexagonale.domain;


import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class DossierCreditTest {


    @Test
    void devraitConstruireUnDossierCreditAvecUnIdEtStatusEnCours(){

        DossierCredit dossier= new DossierCredit(1L);

        assertEquals(1L,dossier.getId());
        assertEquals(StatutDossier.EN_COURS,dossier.getStatut());

    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0L, -1L})
    void devraitRefuserUnIdentifiantInvalide(Long id){

        IllegalArgumentException error= assertThrows(IllegalArgumentException.class,()-> new DossierCredit(id));

        assertEquals("id invalide",error.getMessage());

    }

    @Test
    void devraitColturerUnDossier(){

        DossierCredit dossier= new DossierCredit(1L);

        assertEquals(StatutDossier.EN_COURS, dossier.getStatut());

        dossier.cloturer();

        assertEquals(StatutDossier.CLOTURE, dossier.getStatut());

    }

    @Test
    void devraitRetournerUneErrorSiOnClotureUnDosiierDeuxDois(){

        DossierCredit dossier= new DossierCredit(1L);

        assertEquals(StatutDossier.EN_COURS, dossier.getStatut());

        dossier.cloturer();

        assertEquals(StatutDossier.CLOTURE, dossier.getStatut());

        IllegalStateException error = assertThrows(IllegalStateException.class, dossier::cloturer);

        assertEquals("Le dossier est deja cloture", error.getMessage());

        assertEquals(StatutDossier.CLOTURE, dossier.getStatut());

    }

    @Test
    void devraitReconstituerUnDossierCloture() {
        DossierCredit dossier = DossierCredit.reconstituer(
                1L,
                StatutDossier.CLOTURE
        );

        assertEquals(1L, dossier.getId());
        assertEquals(StatutDossier.CLOTURE, dossier.getStatut());
    }

    @Test
    void devraitReconstituerUnDossierEnCours() {
        DossierCredit dossier = DossierCredit.reconstituer(
                1L,
                StatutDossier.EN_COURS
        );

        assertEquals(1L, dossier.getId());
        assertEquals(StatutDossier.EN_COURS, dossier.getStatut());
    }

    @Test
    void devraitRetournerUnErrurSiOnConstruitAvecUnStatutNull() {

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,()-> DossierCredit.reconstituer(
                1L,
                null
        ));

        assertEquals("statut ne doit pas etre null", error.getMessage());
    }

}
