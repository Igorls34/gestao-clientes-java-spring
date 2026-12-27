package com.dio.cliente.interfaces.web;

import java.time.Instant;
import java.util.Map;

/**
 * Corpo padrão de resposta de erro (retornado pelo {@code TratadorExcecoesGlobal}).
 */
public record RespostaErro(
        Instant timestamp,
        int status,
        String erro,
        String mensagem,
        Map<String, String> campos
) {
}
