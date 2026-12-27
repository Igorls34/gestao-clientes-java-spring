package com.dio.cliente.infraestrutura.persistencia;

import com.dio.cliente.dominio.Nota;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

public class RepositorioNotaEmMemoria implements RepositorioNota {

    private final Map<Long, Nota> notas = new LinkedHashMap<>();
    private final AtomicLong sequencia = new AtomicLong(0);

    @Override
    public Nota salvar(Nota nota) {
        Long id = nota.getId() == null ? sequencia.incrementAndGet() : nota.getId();
        Nota persistida = new Nota(id, nota.getClienteId(), nota.getTexto(), nota.getCriadoEm());
        notas.put(id, persistida);
        return persistida;
    }

    @Override
    public List<Nota> listarPorCliente(Long clienteId) {
        return notas.values().stream()
                .filter(n -> n.getClienteId().equals(clienteId))
                .toList();
    }
}
