package com.architecturehexagonale.infrastructure.adapter.in.rest;

import com.architecturehexagonale.domain.StatutDossier;
import com.architecturehexagonale.infrastructure.adapter.out.persistance.DossierCreditJpaEntity;
import com.architecturehexagonale.infrastructure.adapter.out.persistance.SpringDataDossierCreditRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DossierCreditIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    SpringDataDossierCreditRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();

        repository.save(new DossierCreditJpaEntity(1L, StatutDossier.EN_COURS));
    }

    @Test
    void devraitCloturerUnDossierDeBoutEnBout() throws Exception {

        mockMvc.perform(post("/api/dossiers/1/cloture"))
                .andExpect(status().isNoContent());

        DossierCreditJpaEntity dossier= repository.findById(1L).orElseThrow();

        assertEquals(1L, dossier.getId());
        assertEquals(StatutDossier.CLOTURE, dossier.getStatutDossier());

    }
}
