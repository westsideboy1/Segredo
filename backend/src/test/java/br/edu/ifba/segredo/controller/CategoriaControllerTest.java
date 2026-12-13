package br.edu.ifba.segredo.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CategoriaControllerTest extends TesteDeApi {

    @Test
    void excluirCategoriaMantemOsItensSemCategoria() throws Exception {
        MockHttpSession sessao = cadastrarELogar("ana@teste.com");
        Integer categoriaId = criarCategoria(sessao, "Jogos");
        mvc.perform(post("/api/itens").with(csrf()).session(sessao).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tipo":"NOTA","titulo":"Código da Steam","categoriaId":%d,"texto":"ABC"}"""
                                .formatted(categoriaId)))
                .andExpect(jsonPath("$.categoriaId").value(categoriaId));

        mvc.perform(delete("/api/categorias/" + categoriaId).with(csrf()).session(sessao)).andExpect(status().isNoContent());

        mvc.perform(get("/api/itens").session(sessao))
                .andExpect(jsonPath("$[0].titulo").value("Código da Steam"))
                .andExpect(jsonPath("$[0].categoriaId").doesNotExist());
    }

    @Test
    void naoPermiteNomeRepetido() throws Exception {
        MockHttpSession sessao = cadastrarELogar("ana@teste.com");
        criarCategoria(sessao, "Jogos");

        mvc.perform(post("/api/categorias").with(csrf()).session(sessao).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"jogos\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void naoPermiteUsarCategoriaDeOutroUsuario() throws Exception {
        Integer categoriaDaAna = criarCategoria(cadastrarELogar("ana@teste.com"), "Banco");

        mvc.perform(post("/api/itens").with(csrf()).session(cadastrarELogar("bruno@teste.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tipo":"NOTA","titulo":"Intruso","categoriaId":%d,"texto":"x"}"""
                                .formatted(categoriaDaAna)))
                .andExpect(status().isNotFound());
    }

    private Integer criarCategoria(MockHttpSession sessao, String nome) throws Exception {
        String resposta = mvc.perform(post("/api/categorias").with(csrf()).session(sessao).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"%s\"}".formatted(nome)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(resposta, "$.id");
    }
}
