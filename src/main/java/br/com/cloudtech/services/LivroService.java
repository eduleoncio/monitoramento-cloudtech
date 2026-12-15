package br.com.cloudtech.services;

import br.com.cloudtech.models.Livro;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class LivroService {
    private final Map<Long, Livro> livros = new LinkedHashMap<>();
    private final AtomicLong ids = new AtomicLong();
    public synchronized List<Livro> listar() { return List.copyOf(livros.values()); }
    public synchronized Optional<Livro> buscar(long id) { return Optional.ofNullable(livros.get(id)); }
    public synchronized Livro criar(Livro entrada) {
        var item = new Livro(ids.incrementAndGet(), entrada.titulo(), entrada.autor(), entrada.editora(), entrada.ano(), entrada.categoria(), entrada.status());
        livros.put(item.id(), item); return item;
    }
    public synchronized Optional<Livro> atualizar(long id, Livro entrada) {
        if (!livros.containsKey(id)) return Optional.empty();
        var item = new Livro(id, entrada.titulo(), entrada.autor(), entrada.editora(), entrada.ano(), entrada.categoria(), entrada.status());
        livros.put(id, item); return Optional.of(item);
    }
    public synchronized boolean excluir(long id) { return livros.remove(id) != null; }
}
