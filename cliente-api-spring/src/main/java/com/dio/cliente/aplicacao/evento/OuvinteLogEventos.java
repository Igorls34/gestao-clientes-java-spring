package com.dio.cliente.aplicacao.evento;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Observer no estilo Spring: em vez de registrar manualmente o ouvinte num
 * {@code PublicadorEventosDominio}, o {@code @EventListener} faz o framework
 * invocar este método automaticamente quando o evento é publicado.
 */
@Component
public class OuvinteLogEventos {

    private static final Logger log = LoggerFactory.getLogger(OuvinteLogEventos.class);

    @EventListener
    public void aoOcorrer(EventoStatusClienteAlterado evento) {
        log.info("[auditoria] cliente {} ({}) mudou de status: {} -> {} em {}",
                evento.clienteId(),
                evento.nome(),
                evento.statusAnterior(),
                evento.statusNovo(),
                evento.ocorridoEm());
    }
}
