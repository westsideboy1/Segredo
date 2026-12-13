package br.edu.ifba.segredo.controller;

import br.edu.ifba.segredo.repository.ItemCofreRepository;
import br.edu.ifba.segredo.repository.UsuarioRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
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

    @Test
    void trocarSenhaMestraRecifraOsItensComANovaChave() throws Exception {
        MockHttpSession sessao = cadastrarELogar("ana@teste.com");
        String resposta = mvc.perform(post("/api/itens").with(csrf()).session(sessao).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tipo":"NOTA","titulo":"Wi-Fi","texto":"segredo-ficticio"}"""))
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(resposta, "$.id");
        String cifradoAntes = itemRepository.findById(id.longValue()).orElseThrow().getSegredoCifrado();

        mvc.perform(put("/api/conta/senha").with(csrf()).session(sessao).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"senhaAtual\":\"%s\",\"novaSenha\":\"nova-senha-mestra\"}".formatted(SENHA_MESTRA)))
                .andExpect(status().isNoContent());
        assertThat(itemRepository.findById(id.longValue()).orElseThrow().getSegredoCifrado()).isNotEqualTo(cifradoAntes);

        mvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ana@teste.com\",\"senha\":\"%s\"}".formatted(SENHA_MESTRA)))
                .andExpect(status().isUnauthorized());
        MockHttpSession novaSessao = (MockHttpSession) mvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ana@teste.com\",\"senha\":\"nova-senha-mestra\"}"))
                .andExpect(status().isOk())
                .andReturn().getRequest().getSession();
        mvc.perform(get("/api/itens/" + id).session(novaSessao))
                .andExpect(jsonPath("$.segredo").value("segredo-ficticio"));
    }

    @Test
    void trocarEmailExigeSenhaMestraENomeNao() throws Exception {
        MockHttpSession sessao = cadastrarELogar("ana@teste.com");

        mvc.perform(put("/api/conta").with(csrf()).session(sessao).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Ana Souza\",\"email\":\"ana@teste.com\"}"))
                .andExpect(jsonPath("$.nome").value("Ana Souza"));

        mvc.perform(put("/api/conta").with(csrf()).session(sessao).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Ana\",\"email\":\"nova@teste.com\"}"))
                .andExpect(status().isUnauthorized());

        mvc.perform(put("/api/conta").with(csrf()).session(sessao).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Ana\",\"email\":\"nova@teste.com\",\"senhaAtual\":\"%s\"}".formatted(SENHA_MESTRA)))
                .andExpect(jsonPath("$.email").value("nova@teste.com"));
    }

    @Test
    void emailSemDominioEhRecusado() throws Exception {
        mvc.perform(post("/api/auth/cadastro").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Ana\",\"email\":\"ana@teste\",\"senha\":\"senha-ficticia-123\"}"))
                .andExpect(status().isBadRequest());
    }
}
