package com.dio.cliente.aplicacao.evento;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Subject do Observer: mantém os ouvintes registrados e publica eventos.
 *
 * <p>Implementação "na mão" do mecanismo que no Spring é o
 * {@code ApplicationEventPublisher} + {@code @EventListener}. {@code CopyOnWriteArrayList}
 * evita {@code ConcurrentModificationException} se um ouvinte se auto-remover.
 */
public class PublicadorEventosDominio {

    private final List<OuvinteEventoDominio> ouvintes = new CopyOnWriteArrayList<>();

    public void registrar(OuvinteEventoDominio ouvinte) {
        ouvintes.add(ouvinte);
    }

    public void remover(OuvinteEventoDominio ouvinte) {
        ouvintes.remove(ouvinte);
    }

    public void publicar(EventoStatusClienteAlterado evento) {
        for (OuvinteEventoDominio ouvinte : ouvintes) {
            ouvinte.aoOcorrer(evento);
        }
    }
}
