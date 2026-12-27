package com.dio.cliente.aplicacao.dto;

import jakarta.validation.constraints.NotBlank;

public record CriarNotaRequest(
        @NotBlank(message = "texto da nota é obrigatório") String texto
) {
}
