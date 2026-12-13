package br.edu.ifba.segredo.controller;

import br.edu.ifba.segredo.dto.EstadoCofreResponse;
import br.edu.ifba.segredo.dto.SenhaRequest;
import br.edu.ifba.segredo.service.CofreService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cofre")
public class CofreController {

    private final CofreService cofreService;

    public CofreController(CofreService cofreService) {
        this.cofreService = cofreService;
    }

    @GetMapping("/estado")
    public EstadoCofreResponse estado() {
        return new EstadoCofreResponse(cofreService.estaBloqueado());
    }

    @PostMapping("/bloquear")
    public EstadoCofreResponse bloquear() {
        cofreService.bloquear();
        return estado();
    }

    @PostMapping("/desbloquear")
    public EstadoCofreResponse desbloquear(@Valid @RequestBody SenhaRequest dados,
                                           @AuthenticationPrincipal Long usuarioId) {
        cofreService.desbloquear(usuarioId, dados.senha());
        return estado();
    }
}
