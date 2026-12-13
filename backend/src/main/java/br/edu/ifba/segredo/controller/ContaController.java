package br.edu.ifba.segredo.controller;

import br.edu.ifba.segredo.dto.PerfilRequest;
import br.edu.ifba.segredo.dto.SenhaRequest;
import br.edu.ifba.segredo.dto.TrocaSenhaRequest;
import br.edu.ifba.segredo.dto.UsuarioResponse;
import br.edu.ifba.segredo.service.CofreService;
import br.edu.ifba.segredo.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/conta")
public class ContaController {

    private final UsuarioService usuarioService;
    private final CofreService cofreService;

    public ContaController(UsuarioService usuarioService, CofreService cofreService) {
        this.usuarioService = usuarioService;
        this.cofreService = cofreService;
    }

    @PutMapping
    public UsuarioResponse atualizarPerfil(@Valid @RequestBody PerfilRequest dados,
                                           @AuthenticationPrincipal Long usuarioId) {
        return UsuarioResponse.de(usuarioService.atualizarPerfil(usuarioId, dados));
    }

    @PutMapping("/senha")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void trocarSenhaMestra(@Valid @RequestBody TrocaSenhaRequest dados,
                                  @AuthenticationPrincipal Long usuarioId) {
        cofreService.trocarSenhaMestra(usuarioId, dados.senhaAtual(), dados.novaSenha());
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@Valid @RequestBody SenhaRequest dados, @AuthenticationPrincipal Long usuarioId,
                        HttpServletRequest requisicao) {
        usuarioService.excluirConta(usuarioId, dados.senha());
        encerrarSessao(requisicao);
    }

    private void encerrarSessao(HttpServletRequest requisicao) {
        HttpSession sessao = requisicao.getSession(false);
        if (sessao != null) {
            sessao.invalidate();
        }
        SecurityContextHolder.clearContext();
    }
}
