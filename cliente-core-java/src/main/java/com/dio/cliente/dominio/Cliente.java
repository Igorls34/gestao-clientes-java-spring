package com.dio.cliente.dominio;

import com.dio.cliente.dominio.excecao.OperacaoInvalidaException;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entidade de domínio "Cliente" (raiz do agregado de clientes).
 *
 * <p>Concentra as regras de ciclo de vida: soft delete ({@link #arquivar()} /
 * {@link #reativar()}) e transição de status ({@link #alterarStatus(StatusCliente)}).
 * Não conhece persistência, banco ou framework — por isso o construtor é
 * package-private e a criação acontece via {@link ConstrutorCliente} (Builder).
 */
public class Cliente {

    private Long id;
    private String nome;
    private String documento;
    private String telefone;
    private String email;
    private String origem;
    private StatusCliente status;
    private boolean ativo;
    private LocalDateTime criadoEm;
    private LocalDateTime atualizadoEm;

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

    /** Atualiza dados cadastrais e marca a data de modificação. */
    public void atualizarDados(String nome, String documento, String telefone, String email, String origem) {
        this.nome = Objects.requireNonNull(nome, "nome é obrigatório");
        this.documento = Objects.requireNonNull(documento, "documento é obrigatório");
        this.telefone = telefone;
        this.email = email;
        this.origem = origem;
        this.atualizadoEm = LocalDateTime.now();
    }

    /** Transiciona o status. Não faz nada se o status não mudar. */
    public void alterarStatus(StatusCliente novoStatus) {
        Objects.requireNonNull(novoStatus, "status é obrigatório");
        if (this.status == novoStatus) {
            return;
        }
        this.status = novoStatus;
        this.atualizadoEm = LocalDateTime.now();
    }

    /** Soft delete: arquiva o cliente sem apagar histórico. */
    public void arquivar() {
        if (!this.ativo) {
            throw new OperacaoInvalidaException("Cliente já está arquivado.");
        }
        this.ativo = false;
        this.atualizadoEm = LocalDateTime.now();
    }

    /** Reativa um cliente arquivado. */
    public void reativar() {
        if (this.ativo) {
            throw new OperacaoInvalidaException("Cliente já está ativo.");
        }
        this.ativo = true;
        this.atualizadoEm = LocalDateTime.now();
    }

    /**
     * Atribui o id gerado pela camada de persistência.
     * <p>Chamado apenas por implementações de {@code RepositorioCliente} ao gravar.
     */
    public void definirId(Long id) {
        this.id = id;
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
