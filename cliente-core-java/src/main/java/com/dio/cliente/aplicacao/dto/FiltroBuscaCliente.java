package com.dio.cliente.aplicacao.dto;

import com.dio.cliente.dominio.StatusCliente;

/**
 * Critérios de busca/listagem. Todos os campos são opcionais.
 *
 * @param termo  busca parcial em nome, documento, telefone ou e-mail
 * @param status filtro por status do funil
 * @param ativo  {@code true} só ativos, {@code false} só arquivados, {@code null} todos
 */
public record FiltroBuscaCliente(
        String termo,
        StatusCliente status,
        Boolean ativo
) {
}
