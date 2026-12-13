package br.edu.ifba.segredo.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CofreControllerTest extends TesteDeApi {

    @Test
    void cofreBloqueadoNaoRevelaSegredosAteSerDesbloqueado() throws Exception {
        MockHttpSession sessao = cadastrarELogar("ana@teste.com");
        String resposta = mvc.perform(post("/api/itens").with(csrf()).session(sessao).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tipo":"NOTA","titulo":"Wi-Fi","texto":"senha-do-wifi-ficticia"}"""))
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(resposta, "$.id");

        mvc.perform(post("/api/cofre/bloquear").with(csrf()).session(sessao))
                .andExpect(jsonPath("$.bloqueado").value(true));
        mvc.perform(get("/api/itens/" + id).session(sessao)).andExpect(status().isLocked());

        mvc.perform(post("/api/cofre/desbloquear").with(csrf()).session(sessao).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"senha\":\"senha-errada\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/itens/" + id).session(sessao)).andExpect(status().isLocked());

        mvc.perform(post("/api/cofre/desbloquear").with(csrf()).session(sessao).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"senha\":\"%s\"}".formatted(SENHA_MESTRA)))
                .andExpect(jsonPath("$.bloqueado").value(false));
        mvc.perform(get("/api/itens/" + id).session(sessao))
                .andExpect(jsonPath("$.segredo").value("senha-do-wifi-ficticia"));
    }
}
