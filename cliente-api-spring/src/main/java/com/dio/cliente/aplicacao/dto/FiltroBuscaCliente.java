package com.dio.cliente.aplicacao.dto;

import com.dio.cliente.dominio.StatusCliente;

/**
 * Critérios de busca/listagem (todos opcionais). No controller os parâmetros
 * {@code termo}, {@code status} e {@code ativo} viram este record.
 */
public record FiltroBuscaCliente(
        String termo,
        StatusCliente status,
        Boolean ativo
) {
}
