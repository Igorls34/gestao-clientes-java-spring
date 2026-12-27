package com.dio.cliente.aplicacao.dto;

import com.dio.cliente.dominio.StatusCliente;

import java.time.LocalDateTime;

/**
 * Contrato de saída (read model). No Spring é serializado em JSON pelo Jackson
 * automaticamente — no puro, o JSON era montado à mão.
 */
public record RespostaCliente(
        Long id,
        String nome,
        String documento,
        String telefone,
        String email,
        String origem,
        StatusCliente status,
        boolean ativo,
        LocalDateTime criadoEm,
        LocalDateTime atualizadoEm
) {
}
