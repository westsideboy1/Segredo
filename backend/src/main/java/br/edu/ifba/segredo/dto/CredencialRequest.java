package br.edu.ifba.segredo.dto;

import br.edu.ifba.segredo.entity.Categoria;
import br.edu.ifba.segredo.entity.Credencial;
import br.edu.ifba.segredo.entity.ItemCofre;
import br.edu.ifba.segredo.entity.Usuario;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CredencialRequest(
        @NotBlank @Size(max = 100) String titulo,
        Long categoriaId,
        @NotBlank @Size(max = 255) String url,
        @NotBlank @Size(max = 255) String login,
        @NotBlank @Size(max = 500) String senha) implements ItemRequest {

    @Override
    public String conteudoSigiloso() {
        return senha;
    }

    @Override
    public ItemCofre criarItem(Usuario dono, Categoria categoria) {
        return new Credencial(dono, titulo, categoria, url, login);
    }

    @Override
    public void atualizar(ItemCofre item) {
        if (!(item instanceof Credencial credencial)) {
            throw new IllegalArgumentException("O tipo de um item não pode ser alterado.");
        }
        credencial.alterarAcesso(url, login);
    }
}
