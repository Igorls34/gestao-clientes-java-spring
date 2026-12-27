package com.dio.cliente.aplicacao.evento;

import com.dio.cliente.dominio.StatusCliente;

import java.time.LocalDateTime;

/**
 * Evento de domínio disparado quando o status de um cliente muda
 * (ex.: {@code LEAD -> ATIVO}). Usado para auditoria/log.
 */
public record EventoStatusClienteAlterado(
        Long clienteId,
        String nome,
        StatusCliente statusAnterior,
        StatusCliente statusNovo,
        LocalDateTime ocorridoEm
) {
    /** Compact constructor: preenche {@code ocorridoEm} se não informado. */
    public EventoStatusClienteAlterado {
        if (ocorridoEm == null) {
            ocorridoEm = LocalDateTime.now();
        }
    }
}
