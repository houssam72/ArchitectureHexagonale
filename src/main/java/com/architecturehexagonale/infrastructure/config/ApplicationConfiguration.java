package com.architecturehexagonale.infrastructure.config;

import com.architecturehexagonale.application.port.in.CloturerDossierCreditUseCase;
import com.architecturehexagonale.application.port.out.DossierCreditRepository;
import com.architecturehexagonale.application.service.CloturerDossierCreditService;
import com.architecturehexagonale.infrastructure.adapter.out.persistance.DossierCreditJpaAdapter;
import com.architecturehexagonale.infrastructure.adapter.out.persistance.DossierCreditJpaMapper;
import com.architecturehexagonale.infrastructure.adapter.out.persistance.SpringDataDossierCreditRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfiguration {

    @Bean
    public CloturerDossierCreditUseCase cloturerUseCase(
            DossierCreditRepository repository) {

        return new CloturerDossierCreditService(repository);
    }

    @Bean
    public DossierCreditJpaMapper jpaMapper(){
        return new DossierCreditJpaMapper();
    }

    @Bean
    public DossierCreditRepository jpaAdapter(
            SpringDataDossierCreditRepository springRepository,
            DossierCreditJpaMapper mapper
    ){
        return new DossierCreditJpaAdapter(springRepository,mapper);
    }


}
