package com.dio.cliente.dominio.excecao;

/**
 * Base de todas as exceções de domínio.
 *
 * <p>Ter uma raiz comum permite, por exemplo, um único {@code @ExceptionHandler}
 * no Spring que capture qualquer erro de negócio, além de facilitar o tratamento
 * no CLI do Java puro.
 */
public class ExcecaoDominio extends RuntimeException {

    public ExcecaoDominio(String mensagem) {
        super(mensagem);
    }

    public ExcecaoDominio(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
