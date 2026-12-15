package br.com.cloudtech;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD) // dados em memória zerados a cada teste
@DisplayName("Máquinas e produção")
class MaquinaControllerTest {

    static final String MAQUINA = """
            {"nome":"Máquina CNC 01","tipo":"CNC","setor":"Usinagem","status":"em operação"}
            """;
    static final String PRODUCAO = """
            {"maquinaId":1,"consumoKw":12.5,"horarioAcionamento":"08:30","pecasProduzidas":150}
            """;

    @Autowired
    MockMvc mvc;

    void cadastrarMaquina() throws Exception {
        mvc.perform(post("/maquinas/cadastro").contentType(MediaType.APPLICATION_JSON).content(MAQUINA))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("POST /maquinas/cadastro - cadastra máquina com nome, tipo, setor e status (201)")
    void cadastrarMaquinaRetorna201() throws Exception {
        mvc.perform(post("/maquinas/cadastro").contentType(MediaType.APPLICATION_JSON).content(MAQUINA))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Máquina CNC 01"))
                .andExpect(jsonPath("$.tipo").value("CNC"))
                .andExpect(jsonPath("$.setor").value("Usinagem"))
                .andExpect(jsonPath("$.status").value("em operação"));
    }

    @Test
    @DisplayName("POST /maquinas/cadastro - dados incompletos retornam 400")
    void cadastrarMaquinaInvalida() throws Exception {
        mvc.perform(post("/maquinas/cadastro").contentType(MediaType.APPLICATION_JSON).content("{\"nome\":\"Sem tipo\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /maquinas - lista as máquinas cadastradas (200)")
    void listarMaquinas() throws Exception {
        cadastrarMaquina();
        mvc.perform(get("/maquinas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nome").value("Máquina CNC 01"));
    }

    @Test
    @DisplayName("PUT /maquinas/{id} - atualiza status da máquina (200)")
    void atualizarMaquina() throws Exception {
        cadastrarMaquina();
        mvc.perform(put("/maquinas/1").contentType(MediaType.APPLICATION_JSON).content(MAQUINA.replace("em operação", "em manutenção")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("em manutenção"));
    }

    @Test
    @DisplayName("DELETE /maquinas/{id} - exclui a máquina (204) e depois retorna 404")
    void excluirMaquina() throws Exception {
        cadastrarMaquina();
        mvc.perform(delete("/maquinas/1")).andExpect(status().isNoContent());
        mvc.perform(get("/maquinas/1")).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /producao - registra consumo, horário e peças produzidas (201)")
    void registrarProducao() throws Exception {
        cadastrarMaquina();
        mvc.perform(post("/producao").contentType(MediaType.APPLICATION_JSON).content(PRODUCAO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.maquinaId").value(1))
                .andExpect(jsonPath("$.consumoKw").value(12.5))
                .andExpect(jsonPath("$.horarioAcionamento").exists())
                .andExpect(jsonPath("$.pecasProduzidas").value(150));
    }

    @Test
    @DisplayName("POST /producao - máquina inexistente retorna 400")
    void registrarProducaoMaquinaInexistente() throws Exception {
        mvc.perform(post("/producao").contentType(MediaType.APPLICATION_JSON).content(PRODUCAO))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /producao e /maquinas/{id}/historico - consulta produção e consumo (200)")
    void consultarProducaoEHistorico() throws Exception {
        cadastrarMaquina();
        mvc.perform(post("/producao").contentType(MediaType.APPLICATION_JSON).content(PRODUCAO));
        mvc.perform(post("/producao").contentType(MediaType.APPLICATION_JSON).content(PRODUCAO.replace("150", "50")));

        mvc.perform(get("/producao").param("maquinaId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        mvc.perform(get("/maquinas/1/historico"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.consumoTotalKw").value(25.0))
                .andExpect(jsonPath("$.pecasProduzidasTotal").value(200));
    }
}
