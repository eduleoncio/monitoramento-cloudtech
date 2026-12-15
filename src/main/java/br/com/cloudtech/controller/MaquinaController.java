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
    public Map<String, String> inicio() {
        return Map.of("mensagem", "Bem-vindo ao sistema de monitoramento de máquinas e gerenciamento da Biblioteca CloudTech Solutions",
                "documentacao", "Consulte /documentacao para ver os endpoints");
    }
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

    // Histórico básico de produção e consumo de uma máquina
    @GetMapping("/maquinas/{id}/historico")
    public ResponseEntity<?> historico(@PathVariable long id) {
        var maquina = service.buscar(id);
        if (maquina.isEmpty()) return ResponseEntity.notFound().build();
        List<RegistroProducao> registros = service.listarProducoes(id);
        double consumoTotal = registros.stream().mapToDouble(RegistroProducao::consumoKw).sum();
        int pecasTotal = registros.stream().mapToInt(RegistroProducao::pecasProduzidas).sum();
        Map<String, Object> resposta = new LinkedHashMap<>();
        resposta.put("maquina", maquina.get());
        resposta.put("quantidadeRegistros", registros.size());
        resposta.put("consumoTotalKw", consumoTotal);
        resposta.put("pecasProduzidasTotal", pecasTotal);
        resposta.put("registros", registros);
        return ResponseEntity.ok(resposta);
    }
    private boolean invalida(String... campos) { return Arrays.stream(campos).anyMatch(s -> s == null || s.isBlank()); }
}
