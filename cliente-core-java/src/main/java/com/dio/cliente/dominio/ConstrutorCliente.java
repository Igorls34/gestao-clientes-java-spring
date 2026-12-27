package com.dio.cliente.dominio;

import com.dio.cliente.dominio.excecao.DadosInvalidosException;

import java.time.LocalDateTime;

/**
 * Builder (GoF) para construção fluente e padronizada de {@link Cliente}.
 *
 * <p>Justificativa: centraliza os <em>defaults</em> (status {@code LEAD},
 * {@code ativo = true}, timestamps automáticos) e evita um construtor com 9
 * parâmetros — que seria ilegível e propenso a troca de argumentos.
 */
public class ConstrutorCliente {

    private String nome;
    private String documento;
    private String telefone;
    private String email;
    private String origem;
    private StatusCliente status = StatusCliente.LEAD;
    private boolean ativo = true;
    private LocalDateTime criadoEm;
    private LocalDateTime atualizadoEm;

    public ConstrutorCliente nome(String nome) {
        this.nome = nome;
        return this;
    }

    public ConstrutorCliente documento(String documento) {
        this.documento = documento;
        return this;
    }

    public ConstrutorCliente telefone(String telefone) {
        this.telefone = telefone;
        return this;
    }

    public ConstrutorCliente email(String email) {
        this.email = email;
        return this;
    }

    public ConstrutorCliente origem(String origem) {
        this.origem = origem;
        return this;
    }

    public ConstrutorCliente status(StatusCliente status) {
        this.status = status;
        return this;
    }

    public ConstrutorCliente ativo(boolean ativo) {
        this.ativo = ativo;
        return this;
    }

    public ConstrutorCliente criadoEm(LocalDateTime criadoEm) {
        this.criadoEm = criadoEm;
        return this;
    }

    public ConstrutorCliente atualizadoEm(LocalDateTime atualizadoEm) {
        this.atualizadoEm = atualizadoEm;
        return this;
    }

    public Cliente construir() {
        if (nome == null || nome.isBlank()) {
            throw new DadosInvalidosException("nome é obrigatório");
        }
        if (documento == null || documento.isBlank()) {
            throw new DadosInvalidosException("documento é obrigatório");
        }
        LocalDateTime agora = LocalDateTime.now();
        return new Cliente(
                nome,
                documento,
                telefone,
                email,
                origem,
                status,
                ativo,
                criadoEm != null ? criadoEm : agora,
                atualizadoEm != null ? atualizadoEm : agora
        );
    }
}
