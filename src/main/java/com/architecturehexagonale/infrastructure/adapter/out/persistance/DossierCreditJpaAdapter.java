package com.architecturehexagonale.infrastructure.adapter.out.persistance;

import com.architecturehexagonale.application.port.out.DossierCreditRepository;
import com.architecturehexagonale.domain.DossierCredit;


import java.util.Optional;

public class DossierCreditJpaAdapter implements DossierCreditRepository {

    private final SpringDataDossierCreditRepository springRepository;
    private final DossierCreditJpaMapper mapper;

    public DossierCreditJpaAdapter(SpringDataDossierCreditRepository springRepository, DossierCreditJpaMapper mapper) {
        this.springRepository = springRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<DossierCredit> findById(Long id) {

       return springRepository.findById(id).map(mapper::toDomain);

    }

    @Override
    public DossierCredit save(DossierCredit dossier) {

        DossierCreditJpaEntity dossierCreditEntity=  springRepository.save(mapper.toEntity(dossier));

        return mapper.toDomain(dossierCreditEntity);
    }
}
