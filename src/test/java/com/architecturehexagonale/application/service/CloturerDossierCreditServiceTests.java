package com.architecturehexagonale.application.service;

import com.architecturehexagonale.application.port.out.DossierCreditRepository;
import com.architecturehexagonale.domain.DossierCredit;
import com.architecturehexagonale.domain.StatutDossier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CloturerDossierCreditServiceTests {

    @Mock
    DossierCreditRepository dossierCreditRepository;

    @InjectMocks
    CloturerDossierCreditService service;

    @Test
    void devraitCloturerUndossier(){

        DossierCredit dossier= new DossierCredit(1L);

        when(dossierCreditRepository.findById(1L)).thenReturn(Optional.of(dossier));

        assertEquals(StatutDossier.EN_COURS,dossier.getStatut());

        service.cloturer(1L);

        assertEquals(StatutDossier.CLOTURE,dossier.getStatut());

        ArgumentCaptor<DossierCredit> captor =
                ArgumentCaptor.forClass(DossierCredit.class);

        verify(dossierCreditRepository).findById(1L);
        verify(dossierCreditRepository).save(captor.capture());

        assertEquals(1L, captor.getValue().getId());
        assertEquals(StatutDossier.CLOTURE, captor.getValue().getStatut());


    }

    @Test
    void devraitRetournerUneErreurSiDossierExistePas(){

        when(dossierCreditRepository.findById(1L)).thenReturn(Optional.empty());

        NoSuchElementException error = assertThrows(NoSuchElementException.class,()->service.cloturer(1L));

        assertEquals("Dossier non trouvé", error.getMessage());

        verify(dossierCreditRepository, never())
                .save(any(DossierCredit.class));

    }

    @Test
    void devraitRetournerErreurSiOnVeutCloturerUnDossierQuiEstDejaCloture(){

        DossierCredit dossier= new DossierCredit(1L);
        dossier.cloturer();

        when(dossierCreditRepository.findById(1L)).thenReturn(Optional.of(dossier));

        IllegalStateException error = assertThrows(IllegalStateException.class,()->service.cloturer(1L));

        assertEquals("Le dossier est deja cloture", error.getMessage());

        verify(dossierCreditRepository, never())
                .save(any(DossierCredit.class));

    }



}
