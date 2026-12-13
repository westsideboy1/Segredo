package br.edu.ifba.segredo.repository;

import br.edu.ifba.segredo.entity.ItemCofre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ItemCofreRepository extends JpaRepository<ItemCofre, Long> {

    List<ItemCofre> findByUsuarioIdOrderByTitulo(Long usuarioId);

    Optional<ItemCofre> findByIdAndUsuarioId(Long id, Long usuarioId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update ItemCofre i set i.categoria = null where i.categoria.id = :categoriaId")
    void removerCategoriaDosItens(Long categoriaId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from ItemCofre i where i.usuario.id = :usuarioId")
    void excluirTodosDoUsuario(Long usuarioId);
}
