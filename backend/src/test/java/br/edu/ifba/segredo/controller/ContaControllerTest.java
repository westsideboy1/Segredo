package br.edu.ifba.segredo.controller;

import br.edu.ifba.segredo.repository.ItemCofreRepository;
import br.edu.ifba.segredo.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ContaControllerTest extends TesteDeApi {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ItemCofreRepository itemRepository;

    @Test
    void excluirContaApagaUsuarioItensECategorias() throws Exception {
        MockHttpSession sessao = cadastrarELogar("ana@teste.com");
        mvc.perform(post("/api/categorias").with(csrf()).session(sessao).contentType(MediaType.APPLICATION_JSON)
                .content("{\"nome\":\"Jogos\"}"));
        mvc.perform(post("/api/itens").with(csrf()).session(sessao).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"tipo":"NOTA","titulo":"Wi-Fi","texto":"x"}"""));

        mvc.perform(delete("/api/conta").with(csrf()).session(sessao).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"senha\":\"senha-errada\"}"))
                .andExpect(status().isUnauthorized());
        assertThat(usuarioRepository.existsByEmail("ana@teste.com")).isTrue();

        mvc.perform(delete("/api/conta").with(csrf()).session(sessao).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"senha\":\"%s\"}".formatted(SENHA_MESTRA)))
                .andExpect(status().isNoContent());

        assertThat(usuarioRepository.existsByEmail("ana@teste.com")).isFalse();
        assertThat(itemRepository.count()).isZero();
        assertThat(sessao.isInvalid()).isTrue();
    }
}
