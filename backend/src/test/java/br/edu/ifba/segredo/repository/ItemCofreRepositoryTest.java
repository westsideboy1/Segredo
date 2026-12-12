package br.edu.ifba.segredo.repository;

import br.edu.ifba.segredo.entity.Categoria;
import br.edu.ifba.segredo.entity.CodigosRecuperacao;
import br.edu.ifba.segredo.entity.Credencial;
import br.edu.ifba.segredo.entity.ItemCofre;
import br.edu.ifba.segredo.entity.NotaSegura;
import br.edu.ifba.segredo.entity.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ItemCofreRepositoryTest {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ItemCofreRepository itemCofreRepository;

    @Test
    void consultaPolimorficaDevolveCadaItemComSeuTipoReal() {
        Usuario ana = usuarioRepository.save(new Usuario("Ana", "ana@teste.com", "hash", new byte[16]));
        Categoria trabalho = categoriaRepository.save(new Categoria(ana, "Trabalho"));
        salvar(new Credencial(ana, "GitHub", trabalho, "github.com", "ana"));
        salvar(new NotaSegura(ana, "Wi-Fi de casa", null));
        salvar(new CodigosRecuperacao(ana, "Backup Google", null, "Google", 8));

        List<ItemCofre> itens = itemCofreRepository.findByUsuarioIdOrderByTitulo(ana.getId());

        assertThat(itens).extracting(ItemCofre::resumo)
                .containsExactly("8 códigos de Google", "ana em github.com", "Nota segura");
        assertThat(itens.get(1)).isInstanceOf(Credencial.class);
    }

    @Test
    void naoEncontraItemDeOutroUsuario() {
        Usuario ana = usuarioRepository.save(new Usuario("Ana", "ana@teste.com", "hash", new byte[16]));
        Usuario bruno = usuarioRepository.save(new Usuario("Bruno", "bruno@teste.com", "hash", new byte[16]));
        ItemCofre notaDaAna = salvar(new NotaSegura(ana, "Particular", null));

        assertThat(itemCofreRepository.findByIdAndUsuarioId(notaDaAna.getId(), bruno.getId())).isEmpty();
    }

    private ItemCofre salvar(ItemCofre item) {
        item.guardarSegredoCifrado("cifrado-de-teste");
        return itemCofreRepository.save(item);
    }
}
