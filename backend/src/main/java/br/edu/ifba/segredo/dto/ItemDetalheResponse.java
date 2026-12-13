package br.edu.ifba.segredo.dto;

import br.edu.ifba.segredo.entity.Categoria;
import br.edu.ifba.segredo.entity.ItemCofre;
import br.edu.ifba.segredo.entity.TipoItem;

import java.time.LocalDateTime;
import java.util.Map;

public record ItemDetalheResponse(Long id, TipoItem tipo, String titulo, Long categoriaId,
                                  Map<String, Object> detalhes, String segredo, AvaliacaoSenha avaliacaoSenha,
                                  LocalDateTime criadoEm, LocalDateTime atualizadoEm) {

    public static ItemDetalheResponse de(ItemCofre item, String segredoDecifrado, AvaliacaoSenha avaliacaoSenha) {
        Categoria categoria = item.getCategoria();
        return new ItemDetalheResponse(item.getId(), item.getTipo(), item.getTitulo(),
                categoria == null ? null : categoria.getId(),
                item.detalhes(), segredoDecifrado, avaliacaoSenha, item.getCriadoEm(), item.getAtualizadoEm());
    }
}
