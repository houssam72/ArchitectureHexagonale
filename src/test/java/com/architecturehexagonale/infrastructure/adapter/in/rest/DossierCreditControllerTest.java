package com.architecturehexagonale.infrastructure.adapter.in.rest;

import com.architecturehexagonale.application.port.in.CloturerDossierCreditUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DossierCreditController.class)
class DossierCreditControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    CloturerDossierCreditUseCase useCase;

    @Test
    void devraitCloturerUnDossierViaApi() throws Exception {

        mockMvc.perform(post("/api/dossiers/1/cloture"))
                .andExpect(status().isNoContent());

        verify(useCase).cloturer(1L);

    }
}
