package com.dio.cliente.aplicacao.dto;

import com.dio.cliente.dominio.StatusCliente;

public record AtualizarClienteRequest(
        String nome,
        String documento,
        String telefone,
        String email,
        String origem,
        StatusCliente status
) {
}
