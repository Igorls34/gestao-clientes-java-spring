package com.dio.cliente.aplicacao.dto;

import com.dio.cliente.dominio.StatusCliente;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Contrato de entrada para criação de cliente.
 *
 * <p>No Spring, a validação de formato fica aqui (Bean Validation) e é disparada
 * pelo {@code @Valid} no controller. No projeto puro, a mesma validação era feita
 * manualmente dentro do serviço.
 */
public record CriarClienteRequest(
        @NotBlank(message = "nome é obrigatório") String nome,
        @NotBlank(message = "documento é obrigatório") String documento,
        String telefone,
        @Email(message = "e-mail inválido") String email,
        String origem,
        StatusCliente status
) {
}
