package com.dio.cliente.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Nota rápida vinculada a um cliente.
 *
 * <p>Aqui o {@code clienteId} é um campo simples (igual ao projeto puro), para
 * manter a paridade. Uma aplicação JPA "de verdade" usaria {@code @ManyToOne}.
 */
@Entity
@Table(name = "nota")
public class Nota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cliente_id", nullable = false)
    private Long clienteId;

    @Column(nullable = false)
    private String texto;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    /** Construtor sem argumentos: exigido pelo JPA/Hibernate. */
    protected Nota() {
    }

    public Nota(Long clienteId, String texto, LocalDateTime criadoEm) {
        this.clienteId = Objects.requireNonNull(clienteId, "clienteId é obrigatório");
        this.texto = Objects.requireNonNull(texto, "texto é obrigatório");
        this.criadoEm = criadoEm != null ? criadoEm : LocalDateTime.now();
    }

    /** Fábrica de nova nota (o id é gerado pelo banco). */
    public static Nota nova(Long clienteId, String texto) {
        return new Nota(clienteId, texto, LocalDateTime.now());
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
