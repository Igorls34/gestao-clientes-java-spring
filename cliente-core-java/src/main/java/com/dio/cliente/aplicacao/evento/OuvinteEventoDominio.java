package com.dio.cliente.aplicacao.evento;

/**
 * Observer (GoF): ouvinte de eventos de domínio.
 */
@FunctionalInterface
public interface OuvinteEventoDominio {

    void aoOcorrer(EventoStatusClienteAlterado evento);
}
