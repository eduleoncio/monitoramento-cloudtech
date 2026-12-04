package br.com.cloudtech.controller;

import br.com.cloudtech.models.*;
import br.com.cloudtech.services.MaquinaService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
public class MaquinaController {
    private final MaquinaService service;
    public MaquinaController(MaquinaService service) { this.service = service; }

    @GetMapping("/")
    public Map<String, String> inicio() { return Map.of("mensagem", "API CloudTech de monitoramento industrial", "biblioteca", "Consulte /documentacao"); }
    @GetMapping("/status")
    public Map<String, String> status() { return Map.of("status", "online", "mensagem", "Aplicação de monitoramento em execução"); }
    @GetMapping("/versao")
    public Map<String, String> versao() { return Map.of("versao", "1.0.0"); }

    @GetMapping("/maquinas") public List<Maquina> listar() { return service.listar(); }
    @GetMapping("/maquinas/{id}")
    public ResponseEntity<Maquina> buscar(@PathVariable long id) { return service.buscar(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build()); }
    @PostMapping("/maquinas")
    public ResponseEntity<?> criar(@RequestBody Maquina maquina) {
        if (invalida(maquina.nome(), maquina.tipo(), maquina.setor(), maquina.status())) return ResponseEntity.badRequest().body(Map.of("erro", "nome, tipo, setor e status são obrigatórios"));
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(maquina));
    }
    @PostMapping("/maquinas/cadastro")
    public ResponseEntity<?> cadastrar(@RequestBody Maquina maquina) { return criar(maquina); }
    @PutMapping("/maquinas/{id}")
    public ResponseEntity<?> atualizar(@PathVariable long id, @RequestBody Maquina maquina) {
        if (invalida(maquina.nome(), maquina.tipo(), maquina.setor(), maquina.status())) return ResponseEntity.badRequest().body(Map.of("erro", "nome, tipo, setor e status são obrigatórios"));
        return service.atualizar(id, maquina).<ResponseEntity<?>>map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }
    @DeleteMapping("/maquinas/{id}")
    public ResponseEntity<Void> excluir(@PathVariable long id) { return service.excluir(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build(); }

    @PostMapping("/producao")
    public ResponseEntity<?> registrar(@RequestBody RegistroProducao registro) {
        if (registro.consumoKw() < 0 || registro.pecasProduzidas() < 0 || registro.horarioAcionamento() == null) return ResponseEntity.badRequest().body(Map.of("erro", "consumo, horário e peças devem ser válidos"));
        return service.registrar(registro).<ResponseEntity<?>>map(item -> ResponseEntity.status(HttpStatus.CREATED).body(item)).orElseGet(() -> ResponseEntity.badRequest().body(Map.of("erro", "maquinaId não existe")));
    }
    @GetMapping("/producao") public List<RegistroProducao> producoes(@RequestParam(required = false) Long maquinaId) { return service.listarProducoes(maquinaId); }
    private boolean invalida(String... campos) { return Arrays.stream(campos).anyMatch(s -> s == null || s.isBlank()); }
}
