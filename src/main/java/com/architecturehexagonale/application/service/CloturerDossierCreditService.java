package com.architecturehexagonale.application.service;

import com.architecturehexagonale.application.port.in.CloturerDossierCreditUseCase;
import com.architecturehexagonale.application.port.out.DossierCreditRepository;
import com.architecturehexagonale.domain.DossierCredit;

import java.util.NoSuchElementException;


public class CloturerDossierCreditService implements CloturerDossierCreditUseCase {


    private final DossierCreditRepository dossierCreditRepository;

    public CloturerDossierCreditService(DossierCreditRepository dossierCreditRepository) {
        this.dossierCreditRepository = dossierCreditRepository;
    }


    @Override
    public void cloturer(Long id) {

        DossierCredit dossier =dossierCreditRepository.findById(id).orElseThrow(()->new NoSuchElementException("Dossier non trouvé"));

        dossier.cloturer();

        dossierCreditRepository.save(dossier);

    }
}
