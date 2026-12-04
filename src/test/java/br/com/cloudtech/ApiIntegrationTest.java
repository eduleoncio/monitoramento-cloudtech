package br.com.cloudtech;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {
    @Autowired MockMvc mvc;

    @Test void paginaInicialEStatus() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk()).andExpect(jsonPath("$.mensagem").exists());
        mvc.perform(get("/status")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("online"));
    }
    @Test void crudMaquinaEProducao() throws Exception {
        String maquina = "{\"nome\":\"CNC 01\",\"tipo\":\"CNC\",\"setor\":\"Usinagem\",\"status\":\"em operação\"}";
        mvc.perform(post("/maquinas").contentType(MediaType.APPLICATION_JSON).content(maquina)).andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(1));
        mvc.perform(get("/maquinas")).andExpect(status().isOk()).andExpect(jsonPath("$[0].tipo").value("CNC"));
        mvc.perform(put("/maquinas/1").contentType(MediaType.APPLICATION_JSON).content(maquina.replace("CNC 01", "CNC 02"))).andExpect(status().isOk()).andExpect(jsonPath("$.nome").value("CNC 02"));
        mvc.perform(post("/producao").contentType(MediaType.APPLICATION_JSON).content("{\"maquinaId\":1,\"consumoKw\":12.5,\"horarioAcionamento\":\"08:30:00\",\"pecasProduzidas\":150}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.pecasProduzidas").value(150));
        mvc.perform(get("/producao?maquinaId=1")).andExpect(status().isOk()).andExpect(jsonPath("$[0].consumoKw").value(12.5));
        mvc.perform(delete("/maquinas/1")).andExpect(status().isNoContent());
        mvc.perform(get("/maquinas/1")).andExpect(status().isNotFound());
    }
    @Test void endpointsDaBiblioteca() throws Exception {
        String livro = "{\"titulo\":\"Banco de Dados\",\"autor\":\"Maria Souza\",\"editora\":\"EduTech\",\"ano\":2023,\"categoria\":\"Informática\",\"status\":\"Disponível\"}";
        mvc.perform(post("/livros/cadastrar").contentType(MediaType.APPLICATION_JSON).content(livro)).andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(1));
        mvc.perform(get("/livros")).andExpect(status().isOk()).andExpect(jsonPath("$[0].titulo").value("Banco de Dados"));
        mvc.perform(get("/livros/1")).andExpect(status().isOk()).andExpect(jsonPath("$.autor").value("Maria Souza"));
        mvc.perform(put("/livros/alterar/1").contentType(MediaType.APPLICATION_JSON).content(livro.replace("Banco de Dados", "Banco Essencial"))).andExpect(status().isOk()).andExpect(jsonPath("$.titulo").value("Banco Essencial"));
        mvc.perform(get("/livros/999")).andExpect(status().isNotFound());
        mvc.perform(get("/documentacao")).andExpect(status().isOk()).andExpect(jsonPath("$.endpoints").isArray());
    }
}
