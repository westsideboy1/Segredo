package br.edu.ifba.segredo.controller;

import br.edu.ifba.segredo.dto.CategoriaRequest;
import br.edu.ifba.segredo.dto.CategoriaResponse;
import br.edu.ifba.segredo.service.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public List<CategoriaResponse> listar(@AuthenticationPrincipal Long usuarioId) {
        return categoriaService.listar(usuarioId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaResponse criar(@Valid @RequestBody CategoriaRequest dados, @AuthenticationPrincipal Long usuarioId) {
        return categoriaService.criar(dados, usuarioId);
    }

    @PutMapping("/{id}")
    public CategoriaResponse renomear(@PathVariable Long id, @Valid @RequestBody CategoriaRequest dados,
                                      @AuthenticationPrincipal Long usuarioId) {
        return categoriaService.renomear(id, dados, usuarioId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id, @AuthenticationPrincipal Long usuarioId) {
        categoriaService.excluir(id, usuarioId);
    }
}
