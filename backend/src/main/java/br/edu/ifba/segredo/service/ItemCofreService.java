package br.edu.ifba.segredo.service;

import br.edu.ifba.segredo.dto.ItemDetalheResponse;
import br.edu.ifba.segredo.dto.ItemRequest;
import br.edu.ifba.segredo.dto.ItemResumoResponse;
import br.edu.ifba.segredo.entity.ItemCofre;
import br.edu.ifba.segredo.exception.RecursoNaoEncontradoException;
import br.edu.ifba.segredo.repository.ItemCofreRepository;
import br.edu.ifba.segredo.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ItemCofreService {

    private final ItemCofreRepository itemRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaService categoriaService;
    private final CofreService cofreService;
    private final AnalisadorForcaSenhaService analisador;

    public ItemCofreService(ItemCofreRepository itemRepository, UsuarioRepository usuarioRepository,
                            CategoriaService categoriaService, CofreService cofreService,
                            AnalisadorForcaSenhaService analisador) {
        this.itemRepository = itemRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaService = categoriaService;
        this.cofreService = cofreService;
        this.analisador = analisador;
    }

    @Transactional(readOnly = true)
    public List<ItemResumoResponse> listar(Long usuarioId) {
        return itemRepository.findByUsuarioIdOrderByTitulo(usuarioId).stream()
                .map(ItemResumoResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public ItemDetalheResponse consultar(Long id, Long usuarioId) {
        ItemCofre item = buscarDoUsuario(id, usuarioId);
        return detalhar(item, cofreService.decifrar(item.getSegredoCifrado()));
    }

    @Transactional
    public ItemDetalheResponse criar(ItemRequest dados, Long usuarioId) {
        ItemCofre item = dados.criarItem(usuarioRepository.getReferenceById(usuarioId),
                categoriaService.buscarDoUsuario(dados.categoriaId(), usuarioId));
        guardarSegredo(item, dados);
        return detalhar(itemRepository.save(item), dados.conteudoSigiloso());
    }

    @Transactional
    public ItemDetalheResponse atualizar(Long id, ItemRequest dados, Long usuarioId) {
        ItemCofre item = buscarDoUsuario(id, usuarioId);
        dados.atualizar(item);
        item.alterarTitulo(dados.titulo());
        item.moverPara(categoriaService.buscarDoUsuario(dados.categoriaId(), usuarioId));
        guardarSegredo(item, dados);
        return detalhar(item, dados.conteudoSigiloso());
    }

    @Transactional
    public void excluir(Long id, Long usuarioId) {
        itemRepository.delete(buscarDoUsuario(id, usuarioId));
    }

    private ItemDetalheResponse detalhar(ItemCofre item, String segredo) {
        return ItemDetalheResponse.de(item, segredo, item.segredoEhSenha() ? analisador.avaliar(segredo) : null);
    }

    private void guardarSegredo(ItemCofre item, ItemRequest dados) {
        item.validar();
        item.guardarSegredoCifrado(cofreService.cifrar(dados.conteudoSigiloso()));
    }

    private ItemCofre buscarDoUsuario(Long id, Long usuarioId) {
        return itemRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Item"));
    }
}
