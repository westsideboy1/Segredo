package br.edu.ifba.segredo.dto;

import br.edu.ifba.segredo.entity.Categoria;
import br.edu.ifba.segredo.entity.ItemCofre;
import br.edu.ifba.segredo.entity.NotaSegura;
import br.edu.ifba.segredo.entity.Usuario;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NotaRequest(
        @NotBlank @Size(max = 100) String titulo,
        Long categoriaId,
        @NotBlank @Size(max = 10_000) String texto) implements ItemRequest {

    @Override
    public String conteudoSigiloso() {
        return texto;
    }

    @Override
    public ItemCofre criarItem(Usuario dono, Categoria categoria) {
        return new NotaSegura(dono, titulo, categoria);
    }

    @Override
    public void atualizar(ItemCofre item) {
        if (!(item instanceof NotaSegura)) {
            throw new IllegalArgumentException("O tipo de um item não pode ser alterado.");
        }
    }
}
