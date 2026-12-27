package com.dio.cliente.aplicacao.dto;

import java.time.LocalDateTime;

public record RespostaNota(
        Long id,
        Long clienteId,
        String texto,
        LocalDateTime criadoEm
) {
}
