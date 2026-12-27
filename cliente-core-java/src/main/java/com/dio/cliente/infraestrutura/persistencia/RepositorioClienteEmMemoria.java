package com.dio.cliente.infraestrutura.persistencia;

import com.dio.cliente.dominio.Cliente;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Implementação em memória (usada nos testes e no CLI antes do JDBC).
 *
 * <p>O id é gerado por um contador ({@code AtomicLong}), simulando uma
 * sequência de banco. Guarda a referência da entidade (sem cópia defensiva),
 * o que é aceitável para o MVP de estudo.
 */
public class RepositorioClienteEmMemoria implements RepositorioCliente {

    private final Map<Long, Cliente> clientes = new LinkedHashMap<>();
    private final AtomicLong sequencia = new AtomicLong(0);

    @Override
    public Cliente salvar(Cliente cliente) {
        if (cliente.getId() == null) {
            cliente.definirId(sequencia.incrementAndGet());
        }
        clientes.put(cliente.getId(), cliente);
        return cliente;
    }

    @Override
    public Optional<Cliente> buscarPorId(Long id) {
        return Optional.ofNullable(clientes.get(id));
    }

    @Override
    public Optional<Cliente> buscarPorDocumento(String documento) {
        return clientes.values().stream()
                .filter(c -> c.getDocumento().equals(documento))
                .findFirst();
    }

    @Override
    public List<Cliente> listarTodos() {
        return new ArrayList<>(clientes.values());
    }
}
