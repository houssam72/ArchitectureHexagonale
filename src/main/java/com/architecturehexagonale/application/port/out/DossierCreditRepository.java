package com.architecturehexagonale.application.port.out;

import com.architecturehexagonale.domain.DossierCredit;

import java.util.Optional;


public interface DossierCreditRepository {
    Optional<DossierCredit> findById(Long id);

    DossierCredit save(DossierCredit dossier);

}