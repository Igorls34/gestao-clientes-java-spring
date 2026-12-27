package com.dio.cliente.dominio.excecao;

/**
 * Base de todas as exceções de domínio.
 *
 * <p>No Spring, ter uma raiz comum permite um único {@code @ExceptionHandler}
 * que capture qualquer erro de negócio.
 */
public class ExcecaoDominio extends RuntimeException {

    public ExcecaoDominio(String mensagem) {
        super(mensagem);
    }

    public ExcecaoDominio(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
