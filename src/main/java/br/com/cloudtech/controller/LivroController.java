package br.com.cloudtech.controller;

import br.com.cloudtech.models.Livro;
import br.com.cloudtech.services.LivroService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
public class LivroController {
    private final LivroService service;
    public LivroController(LivroService service) { this.service = service; }
    @GetMapping("/livros") public List<Livro> listar() { return service.listar(); }
    @GetMapping("/livros/{id}")
    public ResponseEntity<Livro> buscar(@PathVariable long id) { return service.buscar(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build()); }
    @PostMapping("/livros/cadastrar")
    public ResponseEntity<?> criar(@RequestBody Livro livro) {
        if (invalido(livro)) return ResponseEntity.badRequest().body(Map.of("erro", "titulo, autor, editora, categoria e status são obrigatórios; ano deve ser positivo"));
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(livro));
    }
    @PutMapping("/livros/alterar/{id}")
    public ResponseEntity<?> atualizar(@PathVariable long id, @RequestBody Livro livro) {
        if (invalido(livro)) return ResponseEntity.badRequest().body(Map.of("erro", "dados do livro inválidos"));
        return service.atualizar(id, livro).<ResponseEntity<?>>map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }
    @DeleteMapping("/livros/{id}")
    public ResponseEntity<Void> excluir(@PathVariable long id) { return service.excluir(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build(); }
    @GetMapping("/documentacao")
    public Map<String, Object> documentacao() {
        return Map.of("endpoints", List.of("/", "/status", "/versao", "/maquinas", "/maquinas/{id}", "/maquinas/cadastro", "/maquinas/{id}/historico", "/producao", "/livros", "/livros/cadastrar", "/livros/alterar/{id}", "/livros/{id}", "/documentacao"));
    }
    private boolean invalido(Livro l) { return l.titulo() == null || l.titulo().isBlank() || l.autor() == null || l.autor().isBlank() || l.editora() == null || l.editora().isBlank() || l.categoria() == null || l.categoria().isBlank() || l.status() == null || l.status().isBlank() || l.ano() < 1; }
}
