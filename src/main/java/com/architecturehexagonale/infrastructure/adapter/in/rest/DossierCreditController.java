package com.architecturehexagonale.infrastructure.adapter.in.rest;

import com.architecturehexagonale.application.port.in.CloturerDossierCreditUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dossiers")
public class DossierCreditController {

    private final CloturerDossierCreditUseCase useCase;

    public DossierCreditController(CloturerDossierCreditUseCase useCase) {
        this.useCase = useCase;
    }


    @PostMapping("/{id}/cloture")
    public ResponseEntity<Void> cloturerUnDossier(@PathVariable Long id){

        useCase.cloturer(id);

       return ResponseEntity.noContent().build();

    }

}
