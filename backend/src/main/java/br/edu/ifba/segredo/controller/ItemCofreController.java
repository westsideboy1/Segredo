package br.edu.ifba.segredo.controller;

import br.edu.ifba.segredo.dto.ItemDetalheResponse;
import br.edu.ifba.segredo.dto.ItemRequest;
import br.edu.ifba.segredo.dto.ItemResumoResponse;
import br.edu.ifba.segredo.service.ItemCofreService;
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
@RequestMapping("/api/itens")
public class ItemCofreController {

    private final ItemCofreService itemService;

    public ItemCofreController(ItemCofreService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    public List<ItemResumoResponse> listar(@AuthenticationPrincipal Long usuarioId) {
        return itemService.listar(usuarioId);
    }

    @GetMapping("/{id}")
    public ItemDetalheResponse consultar(@PathVariable Long id, @AuthenticationPrincipal Long usuarioId) {
        return itemService.consultar(id, usuarioId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ItemDetalheResponse criar(@Valid @RequestBody ItemRequest dados, @AuthenticationPrincipal Long usuarioId) {
        return itemService.criar(dados, usuarioId);
    }

    @PutMapping("/{id}")
    public ItemDetalheResponse atualizar(@PathVariable Long id, @Valid @RequestBody ItemRequest dados,
                                         @AuthenticationPrincipal Long usuarioId) {
        return itemService.atualizar(id, dados, usuarioId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id, @AuthenticationPrincipal Long usuarioId) {
        itemService.excluir(id, usuarioId);
    }
}
