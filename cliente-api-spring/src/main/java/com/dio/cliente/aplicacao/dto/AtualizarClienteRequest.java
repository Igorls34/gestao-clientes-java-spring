package com.dio.cliente.aplicacao.dto;

import com.dio.cliente.dominio.StatusCliente;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record AtualizarClienteRequest(
        @NotBlank(message = "nome é obrigatório") String nome,
        @NotBlank(message = "documento é obrigatório") String documento,
        String telefone,
        @Email(message = "e-mail inválido") String email,
        String origem,
        StatusCliente status
) {
}
