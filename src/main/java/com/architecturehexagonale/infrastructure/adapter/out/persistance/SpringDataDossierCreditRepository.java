package com.architecturehexagonale.infrastructure.adapter.out.persistance;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataDossierCreditRepository extends JpaRepository<DossierCreditJpaEntity,Long> {
}
