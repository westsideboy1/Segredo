package br.edu.ifba.segredo.controller;

import br.edu.ifba.segredo.dto.CadastroRequest;
import br.edu.ifba.segredo.dto.LoginRequest;
import br.edu.ifba.segredo.dto.UsuarioResponse;
import br.edu.ifba.segredo.entity.Usuario;
import br.edu.ifba.segredo.service.CofreService;
import br.edu.ifba.segredo.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioService usuarioService;
    private final CofreService cofreService;
    private final SecurityContextRepository repositorioDoContexto;

    public AuthController(UsuarioService usuarioService, CofreService cofreService,
                          SecurityContextRepository repositorioDoContexto) {
        this.usuarioService = usuarioService;
        this.cofreService = cofreService;
        this.repositorioDoContexto = repositorioDoContexto;
    }

    @PostMapping("/cadastro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse cadastrar(@Valid @RequestBody CadastroRequest dados) {
        return UsuarioResponse.de(usuarioService.cadastrar(dados));
    }

    @PostMapping("/login")
    public UsuarioResponse login(@Valid @RequestBody LoginRequest dados,
                                 HttpServletRequest requisicao, HttpServletResponse resposta) {
        Usuario usuario = usuarioService.autenticar(dados);
        abrirSessao(usuario, requisicao, resposta);
        cofreService.desbloquear(usuario, dados.senha());
        return UsuarioResponse.de(usuario);
    }

    @GetMapping("/eu")
    public UsuarioResponse usuarioLogado(@AuthenticationPrincipal Long usuarioId) {
        return UsuarioResponse.de(usuarioService.buscar(usuarioId));
    }

    private void abrirSessao(Usuario usuario, HttpServletRequest requisicao, HttpServletResponse resposta) {
        requisicao.getSession().invalidate();
        requisicao.getSession(true);
        SecurityContext contexto = SecurityContextHolder.createEmptyContext();
        contexto.setAuthentication(new UsernamePasswordAuthenticationToken(usuario.getId(), null, List.of()));
        SecurityContextHolder.setContext(contexto);
        repositorioDoContexto.saveContext(contexto, requisicao, resposta);
    }
}
