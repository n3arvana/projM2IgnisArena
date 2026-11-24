package com.eventos.api;

import com.eventos.controller.BilheteController;
import com.eventos.model.OpcaoAdicional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Catálogo de adicionais que podem ser comprados junto com o bilhete. */
@RestController
@RequestMapping("/api/adicionais")
public class AdicionalRestController {

    private final BilheteController bilheteController;

    public AdicionalRestController(BilheteController bilheteController) {
        this.bilheteController = bilheteController;
    }

    @GetMapping
    public List<OpcaoAdicional> listar() {
        return bilheteController.listarAdicionaisDisponiveis();
    }
}
