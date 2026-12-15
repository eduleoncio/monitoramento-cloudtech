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
@DisplayName("Biblioteca - livros")
class LivroControllerTest {

    static final String LIVRO = """
            {"titulo":"Banco de Dados para Iniciantes","autor":"Maria Souza","editora":"EduTech",
             "ano":2023,"categoria":"Informática","status":"Disponível"}
            """;
    static final String LIVRO_ALTERADO = """
            {"titulo":"Banco de Dados Essencial","autor":"Maria Souza","editora":"EduTech",
             "ano":2024,"categoria":"Banco de Dados","status":"Emprestado"}
            """;

    @Autowired
    MockMvc mvc;

    void cadastrarLivro() throws Exception {
        mvc.perform(post("/livros/cadastrar").contentType(MediaType.APPLICATION_JSON).content(LIVRO))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("GET /livros - retorna a lista de livros (200)")
    void listarLivros() throws Exception {
        cadastrarLivro();
        mvc.perform(get("/livros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].titulo").value("Banco de Dados para Iniciantes"));
    }

    @Test
    @DisplayName("POST /livros/cadastrar - cadastra livro (201)")
    void cadastrarLivroRetorna201() throws Exception {
        mvc.perform(post("/livros/cadastrar").contentType(MediaType.APPLICATION_JSON).content(LIVRO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.autor").value("Maria Souza"))
                .andExpect(jsonPath("$.status").value("Disponível"));
    }

    @Test
    @DisplayName("GET /livros/{id} - retorna os dados do livro solicitado (200)")
    void consultarPorId() throws Exception {
        cadastrarLivro();
        mvc.perform(get("/livros/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.editora").value("EduTech"));
    }

    @Test
    @DisplayName("PUT /livros/alterar/{id} - atualiza as informações do livro (200)")
    void alterarLivro() throws Exception {
        cadastrarLivro();
        mvc.perform(put("/livros/alterar/1").contentType(MediaType.APPLICATION_JSON).content(LIVRO_ALTERADO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Banco de Dados Essencial"))
                .andExpect(jsonPath("$.status").value("Emprestado"));
        mvc.perform(get("/livros/1"))
                .andExpect(jsonPath("$.ano").value(2024));
    }

    @Test
    @DisplayName("GET /livros/{id} - ID inexistente retorna 404")
    void livroInexistente() throws Exception {
        mvc.perform(get("/livros/999")).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /livros/{id} - exclui o livro (204)")
    void excluirLivro() throws Exception {
        cadastrarLivro();
        mvc.perform(delete("/livros/1")).andExpect(status().isNoContent());
        mvc.perform(get("/livros/1")).andExpect(status().isNotFound());
    }
}
