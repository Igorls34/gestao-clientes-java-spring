package com.dio.cliente.aplicacao.evento;

import com.dio.cliente.dominio.StatusCliente;

import java.time.LocalDateTime;

/**
 * Evento de domínio disparado quando o status de um cliente muda.
 *
 * <p>No Spring, não precisa estender {@code ApplicationEvent}: o
 * {@code ApplicationEventPublisher} aceita qualquer objeto.
 */
public record EventoStatusClienteAlterado(
        Long clienteId,
        String nome,
        StatusCliente statusAnterior,
        StatusCliente statusNovo,
        LocalDateTime ocorridoEm
) {
    public EventoStatusClienteAlterado {
        if (ocorridoEm == null) {
            ocorridoEm = LocalDateTime.now();
        }
    }
}
