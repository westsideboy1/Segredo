package br.edu.ifba.segredo.dto;

import br.edu.ifba.segredo.entity.Categoria;
import br.edu.ifba.segredo.entity.CodigosRecuperacao;
import br.edu.ifba.segredo.entity.ItemCofre;
import br.edu.ifba.segredo.entity.Usuario;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CodigosRequest(
        @NotBlank @Size(max = 100) String titulo,
        Long categoriaId,
        @NotBlank @Size(max = 255) String servico,
        @NotEmpty @Size(max = 50) List<@NotBlank String> codigos) implements ItemRequest {

    @Override
    public String conteudoSigiloso() {
        return String.join("\n", codigos);
    }

    @Override
    public ItemCofre criarItem(Usuario dono, Categoria categoria) {
        return new CodigosRecuperacao(dono, titulo, categoria, servico, codigos.size());
    }

    @Override
    public void atualizar(ItemCofre item) {
        if (!(item instanceof CodigosRecuperacao codigosRecuperacao)) {
            throw new IllegalArgumentException("O tipo de um item não pode ser alterado.");
        }
        codigosRecuperacao.alterarCodigos(servico, codigos.size());
    }
}
