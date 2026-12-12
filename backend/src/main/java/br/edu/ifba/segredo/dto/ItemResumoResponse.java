package br.edu.ifba.segredo.dto;

import br.edu.ifba.segredo.entity.Categoria;
import br.edu.ifba.segredo.entity.ItemCofre;
import br.edu.ifba.segredo.entity.TipoItem;

import java.time.LocalDateTime;

public record ItemResumoResponse(Long id, TipoItem tipo, String titulo, String resumo,
                                 Long categoriaId, String categoriaNome, LocalDateTime atualizadoEm) {

    public static ItemResumoResponse de(ItemCofre item) {
        Categoria categoria = item.getCategoria();
        return new ItemResumoResponse(item.getId(), item.getTipo(), item.getTitulo(), item.resumo(),
                categoria == null ? null : categoria.getId(),
                categoria == null ? null : categoria.getNome(),
                item.getAtualizadoEm());
    }
}
