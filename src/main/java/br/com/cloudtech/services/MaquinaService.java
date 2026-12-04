package br.com.cloudtech.services;

import br.com.cloudtech.models.*;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class MaquinaService {
    private final Map<Long, Maquina> maquinas = new LinkedHashMap<>();
    private final Map<Long, RegistroProducao> producoes = new LinkedHashMap<>();
    private final AtomicLong maquinaIds = new AtomicLong();
    private final AtomicLong producaoIds = new AtomicLong();

    public synchronized List<Maquina> listar() { return List.copyOf(maquinas.values()); }
    public synchronized Optional<Maquina> buscar(long id) { return Optional.ofNullable(maquinas.get(id)); }
    public synchronized Maquina criar(Maquina entrada) {
        var item = new Maquina(maquinaIds.incrementAndGet(), entrada.nome(), entrada.tipo(), entrada.setor(), entrada.status());
        maquinas.put(item.id(), item); return item;
    }
    public synchronized Optional<Maquina> atualizar(long id, Maquina entrada) {
        if (!maquinas.containsKey(id)) return Optional.empty();
        var item = new Maquina(id, entrada.nome(), entrada.tipo(), entrada.setor(), entrada.status());
        maquinas.put(id, item); return Optional.of(item);
    }
    public synchronized boolean excluir(long id) { return maquinas.remove(id) != null; }
    public synchronized Optional<RegistroProducao> registrar(RegistroProducao entrada) {
        if (!maquinas.containsKey(entrada.maquinaId())) return Optional.empty();
        var item = new RegistroProducao(producaoIds.incrementAndGet(), entrada.maquinaId(), entrada.consumoKw(), entrada.horarioAcionamento(), entrada.pecasProduzidas());
        producoes.put(item.id(), item); return Optional.of(item);
    }
    public synchronized List<RegistroProducao> listarProducoes(Long maquinaId) {
        return producoes.values().stream().filter(p -> maquinaId == null || p.maquinaId().equals(maquinaId)).toList();
    }
}
