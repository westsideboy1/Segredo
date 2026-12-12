package br.edu.ifba.segredo.service;

import br.edu.ifba.segredo.entity.Categoria;
import br.edu.ifba.segredo.exception.RecursoNaoEncontradoException;
import br.edu.ifba.segredo.repository.CategoriaRepository;
import org.springframework.stereotype.Service;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    public Categoria buscarDoUsuario(Long categoriaId, Long usuarioId) {
        if (categoriaId == null) {
            return null;
        }
        return categoriaRepository.findByIdAndUsuarioId(categoriaId, usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria"));
    }
}
