package com.dio.cliente.dominio;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Nota rápida de atendimento/follow-up vinculada a um cliente.
 *
 * <p>Imutável após a criação: uma nota é um registro histórico. O {@code id} é
 * atribuído pelo repositório (que devolve uma nova instância com o id definido).
 */
public class Nota {

    private final Long id;
    private final Long clienteId;
    private final String texto;
    private final LocalDateTime criadoEm;

    public Nota(Long id, Long clienteId, String texto, LocalDateTime criadoEm) {
        this.id = id;
        this.clienteId = Objects.requireNonNull(clienteId, "clienteId é obrigatório");
        this.texto = Objects.requireNonNull(texto, "texto é obrigatório");
        this.criadoEm = criadoEm != null ? criadoEm : LocalDateTime.now();
    }

    /** Fábrica de nova nota (sem id — será atribuído na persistência). */
    public static Nota nova(Long clienteId, String texto) {
        return new Nota(null, clienteId, texto, LocalDateTime.now());
    }

    public Long getId() {
        return id;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public String getTexto() {
        return texto;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }
}
