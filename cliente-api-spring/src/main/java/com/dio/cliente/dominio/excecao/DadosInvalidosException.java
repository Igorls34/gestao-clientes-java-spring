package com.dio.cliente.dominio.excecao;

/**
 * Erro de validação de campos simples (nome, e-mail, telefone etc.).
 */
public class DadosInvalidosException extends ExcecaoDominio {

    public DadosInvalidosException(String mensagem) {
        super(mensagem);
    }
}
