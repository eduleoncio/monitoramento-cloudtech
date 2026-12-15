package br.com.cloudtech;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Endpoints gerais da aplicação")
class AplicacaoControllerTest {

    @Autowired
    MockMvc mvc;

    @Test
    @DisplayName("GET / - página inicial responde 200 com mensagem de boas-vindas")
    void paginaInicial() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensagem").exists());
    }

    @Test
    @DisplayName("GET /status - retorna aplicação online (200)")
    void statusOnline() throws Exception {
        mvc.perform(get("/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("online"))
                .andExpect(jsonPath("$.mensagem").value("Aplicação de monitoramento em execução"));
    }

    @Test
    @DisplayName("GET /versao - retorna a versão da aplicação (200)")
    void versao() throws Exception {
        mvc.perform(get("/versao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.versao").value("1.0.0"));
    }

    @Test
    @DisplayName("GET /documentacao - lista os endpoints disponíveis (200)")
    void documentacao() throws Exception {
        mvc.perform(get("/documentacao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.endpoints").isArray())
                .andExpect(jsonPath("$.endpoints", hasItem("/livros/cadastrar")))
                .andExpect(jsonPath("$.endpoints", hasItem("/maquinas")));
    }
}
