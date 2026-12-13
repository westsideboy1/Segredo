package br.edu.ifba.segredo.controller;

import br.edu.ifba.segredo.repository.ItemCofreRepository;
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

class ItemCofreControllerTest extends TesteDeApi {

    private static final String CREDENCIAL = """
            {"tipo":"CREDENCIAL","titulo":"Steam","url":"store.steampowered.com",
             "login":"eduardo","senha":"senha-ficticia-steam"}""";

    @Autowired
    private ItemCofreRepository itemRepository;

    @Test
    void criaListaConsultaEditaEExcluiUmaCredencial() throws Exception {
        MockHttpSession sessao = cadastrarELogar("ana@teste.com");

        String resposta = mvc.perform(post("/api/itens").with(csrf()).session(sessao)
                        .contentType(MediaType.APPLICATION_JSON).content(CREDENCIAL))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(resposta, "$.id");

        assertThat(itemRepository.findById(id.longValue()).orElseThrow().getSegredoCifrado())
                .doesNotContain("senha-ficticia-steam");

        mvc.perform(get("/api/itens").session(sessao))
                .andExpect(jsonPath("$[0].resumo").value("eduardo em store.steampowered.com"))
                .andExpect(jsonPath("$[0].segredo").doesNotExist());

        mvc.perform(get("/api/itens/" + id).session(sessao))
                .andExpect(jsonPath("$.segredo").value("senha-ficticia-steam"))
                .andExpect(jsonPath("$.detalhes.login").value("eduardo"))
                .andExpect(jsonPath("$.avaliacaoSenha.forca").value("MEDIA"));

        mvc.perform(put("/api/itens/" + id).with(csrf()).session(sessao).contentType(MediaType.APPLICATION_JSON)
                        .content(CREDENCIAL.replace("senha-ficticia-steam", "nova-senha-ficticia")))
                .andExpect(status().isOk());
        mvc.perform(get("/api/itens/" + id).session(sessao))
                .andExpect(jsonPath("$.segredo").value("nova-senha-ficticia"));

        mvc.perform(delete("/api/itens/" + id).with(csrf()).session(sessao)).andExpect(status().isNoContent());
        mvc.perform(get("/api/itens/" + id).session(sessao)).andExpect(status().isNotFound());
    }

    @Test
    void criaCodigosDeRecuperacaoComResumoProprio() throws Exception {
        MockHttpSession sessao = cadastrarELogar("ana@teste.com");

        mvc.perform(post("/api/itens").with(csrf()).session(sessao).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tipo":"CODIGOS","titulo":"Backup Google","servico":"Google",
                                 "codigos":["1111-2222","3333-4444","5555-6666"]}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.segredo").value("1111-2222\n3333-4444\n5555-6666"));

        mvc.perform(get("/api/itens").session(sessao))
                .andExpect(jsonPath("$[0].resumo").value("3 códigos de Google"));
    }

    @Test
    void outroUsuarioNaoEnxergaOItem() throws Exception {
        String resposta = mvc.perform(post("/api/itens").with(csrf()).session(cadastrarELogar("ana@teste.com"))
                        .contentType(MediaType.APPLICATION_JSON).content(CREDENCIAL))
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(resposta, "$.id");

        MockHttpSession sessaoDoBruno = cadastrarELogar("bruno@teste.com");
        mvc.perform(get("/api/itens/" + id).session(sessaoDoBruno)).andExpect(status().isNotFound());
        mvc.perform(delete("/api/itens/" + id).with(csrf()).session(sessaoDoBruno)).andExpect(status().isNotFound());
    }

    @Test
    void naoPermiteTrocarOTipoDoItem() throws Exception {
        MockHttpSession sessao = cadastrarELogar("ana@teste.com");
        String resposta = mvc.perform(post("/api/itens").with(csrf()).session(sessao)
                        .contentType(MediaType.APPLICATION_JSON).content(CREDENCIAL))
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(resposta, "$.id");

        mvc.perform(put("/api/itens/" + id).with(csrf()).session(sessao).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tipo":"NOTA","titulo":"Virou nota","texto":"texto"}"""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void credencialSemSenhaEhRecusada() throws Exception {
        mvc.perform(post("/api/itens").with(csrf()).session(cadastrarELogar("ana@teste.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tipo":"CREDENCIAL","titulo":"Steam","url":"steam.com","login":"eduardo"}"""))
                .andExpect(status().isBadRequest());
    }
}
