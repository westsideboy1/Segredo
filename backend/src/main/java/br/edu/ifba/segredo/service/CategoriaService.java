package br.edu.ifba.segredo.service;

import br.edu.ifba.segredo.dto.CategoriaRequest;
import br.edu.ifba.segredo.dto.CategoriaResponse;
import br.edu.ifba.segredo.entity.Categoria;
import br.edu.ifba.segredo.exception.RecursoNaoEncontradoException;
import br.edu.ifba.segredo.repository.CategoriaRepository;
import br.edu.ifba.segredo.repository.ItemCofreRepository;
import br.edu.ifba.segredo.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ItemCofreRepository itemRepository;
    private final UsuarioRepository usuarioRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, ItemCofreRepository itemRepository,
                            UsuarioRepository usuarioRepository) {
        this.categoriaRepository = categoriaRepository;
        this.itemRepository = itemRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar(Long usuarioId) {
        return categoriaRepository.findByUsuarioIdOrderByNome(usuarioId).stream()
                .map(CategoriaResponse::de)
                .toList();
    }

    @Transactional
    public CategoriaResponse criar(CategoriaRequest dados, Long usuarioId) {
        String nome = nomeDisponivel(dados.nome(), usuarioId);
        Categoria categoria = new Categoria(usuarioRepository.getReferenceById(usuarioId), nome);
        return CategoriaResponse.de(categoriaRepository.save(categoria));
    }

    @Transactional
    public CategoriaResponse renomear(Long id, CategoriaRequest dados, Long usuarioId) {
        Categoria categoria = buscarDoUsuario(id, usuarioId);
        if (!categoria.getNome().equalsIgnoreCase(dados.nome().trim())) {
            categoria.renomear(nomeDisponivel(dados.nome(), usuarioId));
        }
        return CategoriaResponse.de(categoria);
    }

    @Transactional
    public void excluir(Long id, Long usuarioId) {
        Categoria categoria = buscarDoUsuario(id, usuarioId);
        itemRepository.removerCategoriaDosItens(categoria.getId());
        categoriaRepository.delete(categoria);
    }

    public Categoria buscarDoUsuario(Long categoriaId, Long usuarioId) {
        if (categoriaId == null) {
            return null;
        }
        return categoriaRepository.findByIdAndUsuarioId(categoriaId, usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria"));
    }

    private String nomeDisponivel(String nome, Long usuarioId) {
        String nomeLimpo = nome.trim();
        if (categoriaRepository.existsByUsuarioIdAndNomeIgnoreCase(usuarioId, nomeLimpo)) {
            throw new IllegalArgumentException("Você já tem uma categoria com esse nome.");
        }
        return nomeLimpo;
    }
}
