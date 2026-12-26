package com.architecturehexagonale.infrastructure.adapter.out.persistance;

import com.architecturehexagonale.domain.DossierCredit;
import com.architecturehexagonale.domain.StatutDossier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class DossierCreditJpaAdapterTest {

    @Mock
    SpringDataDossierCreditRepository  springRepository;

    @Spy
    DossierCreditJpaMapper mapper = new DossierCreditJpaMapper();

    @InjectMocks
    DossierCreditJpaAdapter adapter;

    @Test
    void devraitTrouverUnDossierEtAdapterAvecLeDomain(){

        DossierCreditJpaEntity dossierEntity = new DossierCreditJpaEntity(1L, StatutDossier.EN_COURS);

        when(springRepository.findById(1L)).thenReturn(Optional.of(dossierEntity));



        DossierCredit dossier = adapter.findById(1L).orElseThrow();

        assertEquals(1L,dossier.getId());
        assertEquals(StatutDossier.EN_COURS,dossier.getStatut());


    }

    @Test
    void devraitEnregistrerUnDossierEtRetournerLeDomain(){

        DossierCreditJpaEntity dossierEntity = new DossierCreditJpaEntity(1L, StatutDossier.EN_COURS);


        when(springRepository.save(any(DossierCreditJpaEntity.class))).thenReturn(dossierEntity);

        ArgumentCaptor<DossierCreditJpaEntity> captor =
                ArgumentCaptor.forClass(DossierCreditJpaEntity.class);


        DossierCredit dossierSaved = adapter.save(new DossierCredit(1L));

        verify(springRepository).save(captor.capture());

        assertEquals(1L, captor.getValue().getId());
        assertEquals(StatutDossier.EN_COURS, captor.getValue().getStatutDossier());


        assertEquals(1L, dossierSaved.getId());
        assertEquals(StatutDossier.EN_COURS, dossierSaved.getStatut());


    }

    @Test
    void devraitRetournerEmptySiDossierInexistant() {

        when(springRepository.findById(99L))
                .thenReturn(Optional.empty());

        Optional<DossierCredit> result = adapter.findById(99L);

        assertTrue(result.isEmpty());

        verify(springRepository).findById(99L);
    }




}
