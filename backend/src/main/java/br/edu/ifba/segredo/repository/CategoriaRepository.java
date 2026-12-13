package br.edu.ifba.segredo.repository;

import br.edu.ifba.segredo.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    List<Categoria> findByUsuarioIdOrderByNome(Long usuarioId);

    Optional<Categoria> findByIdAndUsuarioId(Long id, Long usuarioId);

    boolean existsByUsuarioIdAndNomeIgnoreCase(Long usuarioId, String nome);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from Categoria c where c.usuario.id = :usuarioId")
    void excluirTodasDoUsuario(Long usuarioId);
}
