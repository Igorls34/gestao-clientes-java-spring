package com.dio.cliente.infraestrutura.persistencia;

import com.dio.cliente.dominio.Cliente;

import java.util.List;
import java.util.Optional;

/**
 * Porta de persistência de clientes (Repository pattern).
 *
 * <p>O domínio e a aplicação dependem apenas desta interface; a implementação
 * concreta (memória ou JDBC) fica na infraestrutura e é injetada na montagem.
 */
public interface RepositorioCliente {

    /** Salva (insere ou atualiza) e devolve a entidade persistida. */
    Cliente salvar(Cliente cliente);

    Optional<Cliente> buscarPorId(Long id);

    /** Busca por documento normalizado (apenas dígitos). */
    Optional<Cliente> buscarPorDocumento(String documento);

    List<Cliente> listarTodos();
}
