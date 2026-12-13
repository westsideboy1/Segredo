package br.edu.ifba.segredo.controller;

import br.edu.ifba.segredo.dto.AvaliacaoSenha;
import br.edu.ifba.segredo.dto.SenhaGeradaResponse;
import br.edu.ifba.segredo.dto.SenhaRequest;
import br.edu.ifba.segredo.service.AnalisadorForcaSenhaService;
import br.edu.ifba.segredo.service.GeradorSenhaService;
import br.edu.ifba.segredo.service.TipoCaractere;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.EnumSet;
import java.util.Set;

@RestController
@RequestMapping("/api/senhas")
public class SenhaController {

    private final GeradorSenhaService gerador;
    private final AnalisadorForcaSenhaService analisador;

    public SenhaController(GeradorSenhaService gerador, AnalisadorForcaSenhaService analisador) {
        this.gerador = gerador;
        this.analisador = analisador;
    }

    @GetMapping("/gerar")
    public SenhaGeradaResponse gerar(@RequestParam(defaultValue = "16") int tamanho,
                                     @RequestParam(required = false) Set<TipoCaractere> tipos) {
        String senha = gerador.gerar(tamanho, tipos == null ? EnumSet.allOf(TipoCaractere.class) : tipos);
        return new SenhaGeradaResponse(senha, analisador.avaliar(senha));
    }

    @PostMapping("/avaliar")
    public AvaliacaoSenha avaliar(@Valid @RequestBody SenhaRequest dados) {
        return analisador.avaliar(dados.senha());
    }
}
