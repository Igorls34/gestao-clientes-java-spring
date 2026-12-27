package com.dio.cliente.aplicacao.evento;

/**
 * Observer concreto: registra no console (auditoria) as mudanças de status.
 */
public class OuvinteLogEventos implements OuvinteEventoDominio {

    @Override
    public void aoOcorrer(EventoStatusClienteAlterado evento) {
        System.out.printf("[auditoria] cliente %d (%s): %s -> %s em %s%n",
                evento.clienteId(),
                evento.nome(),
                evento.statusAnterior(),
                evento.statusNovo(),
                evento.ocorridoEm());
    }
}
