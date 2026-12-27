package com.dio.cliente.dominio;

/**
 * Ciclo de vida do cliente no funil comercial.
 *
 * <p>A transição {@code LEAD -> ATIVO} é o gatilho do evento de domínio
 * {@code EventoStatusClienteAlterado} (auditoria/log).
 */
public enum StatusCliente {
    LEAD,
    ATIVO,
    PAUSADO,
    ENCERRADO
}
