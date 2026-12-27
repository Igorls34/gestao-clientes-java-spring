package com.dio.cliente.aplicacao.dto;

import com.dio.cliente.dominio.StatusCliente;

/**
 * Contrato de entrada para criação de cliente.
 * <p>{@code status} é opcional — se ausente, o serviço assume {@code LEAD}.
 */
public record CriarClienteRequest(
        String nome,
        String documento,
        String telefone,
        String email,
        String origem,
        StatusCliente status
) {
}
