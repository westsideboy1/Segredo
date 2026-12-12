package br.edu.ifba.segredo.repository;

import br.edu.ifba.segredo.entity.ItemCofre;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ItemCofreRepository extends JpaRepository<ItemCofre, Long> {

    List<ItemCofre> findByUsuarioIdOrderByTitulo(Long usuarioId);

    Optional<ItemCofre> findByIdAndUsuarioId(Long id, Long usuarioId);
}
