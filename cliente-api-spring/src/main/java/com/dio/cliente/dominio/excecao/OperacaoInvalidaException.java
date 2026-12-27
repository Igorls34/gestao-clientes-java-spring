package com.dio.cliente.dominio.excecao;

/**
 * Tentativa de transição de estado inválida (ex.: arquivar cliente já arquivado).
 */
public class OperacaoInvalidaException extends ExcecaoDominio {

    public OperacaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}
