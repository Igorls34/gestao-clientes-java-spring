package com.dio.cliente.infraestrutura.persistencia;

import com.dio.cliente.dominio.Nota;

import java.util.List;

public interface RepositorioNota {

    Nota salvar(Nota nota);

    List<Nota> listarPorCliente(Long clienteId);
}
