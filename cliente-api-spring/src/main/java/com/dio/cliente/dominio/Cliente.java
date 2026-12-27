package com.dio.cliente.dominio;

import com.dio.cliente.dominio.excecao.OperacaoInvalidaException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entidade de domínio "Cliente" (raiz do agregado) mapeada pelo JPA.
 *
 * <p>As <b>regras de negócio</b> (soft delete e transição de status) são as
 * mesmas do projeto puro. O que muda é a infraestrutura: aqui o Hibernate
 * persiste os campos automaticamente a partir das anotações (no puro, o SQL e o
 * mapeamento {@code ResultSet -> Cliente} eram feitos à mão).
 */
@Entity
@Table(name = "cliente")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, unique = true)
    private String documento;

    private String telefone;
    private String email;
    private String origem;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusCliente status;

    @Column(nullable = false)
    private boolean ativo;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    /** Construtor sem argumentos: exigido pelo JPA/Hibernate. */
    protected Cliente() {
    }

    Cliente(String nome, String documento, String telefone, String email,
            String origem, StatusCliente status, boolean ativo,
            LocalDateTime criadoEm, LocalDateTime atualizadoEm) {
        this.nome = Objects.requireNonNull(nome, "nome é obrigatório");
        this.documento = Objects.requireNonNull(documento, "documento é obrigatório");
        this.telefone = telefone;
        this.email = email;
        this.origem = origem;
        this.status = Objects.requireNonNull(status, "status é obrigatório");
        this.ativo = ativo;
        this.criadoEm = criadoEm;
        this.atualizadoEm = atualizadoEm;
    }

    public void atualizarDados(String nome, String documento, String telefone, String email, String origem) {
        this.nome = Objects.requireNonNull(nome, "nome é obrigatório");
        this.documento = Objects.requireNonNull(documento, "documento é obrigatório");
        this.telefone = telefone;
        this.email = email;
        this.origem = origem;
        this.atualizadoEm = LocalDateTime.now();
    }

    public void alterarStatus(StatusCliente novoStatus) {
        Objects.requireNonNull(novoStatus, "status é obrigatório");
        if (this.status == novoStatus) {
            return;
        }
        this.status = novoStatus;
        this.atualizadoEm = LocalDateTime.now();
    }

    public void arquivar() {
        if (!this.ativo) {
            throw new OperacaoInvalidaException("Cliente já está arquivado.");
        }
        this.ativo = false;
        this.atualizadoEm = LocalDateTime.now();
    }

    public void reativar() {
        if (this.ativo) {
            throw new OperacaoInvalidaException("Cliente já está ativo.");
        }
        this.ativo = true;
        this.atualizadoEm = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getDocumento() {
        return documento;
    }

    public String getTelefone() {
        return telefone;
    }

    public String getEmail() {
        return email;
    }

    public String getOrigem() {
        return origem;
    }

    public StatusCliente getStatus() {
        return status;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public LocalDateTime getAtualizadoEm() {
        return atualizadoEm;
    }
}
