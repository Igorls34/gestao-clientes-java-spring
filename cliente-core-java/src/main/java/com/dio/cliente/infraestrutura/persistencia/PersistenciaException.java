package com.dio.cliente.infraestrutura.persistencia;

/**
 * Erro de infraestrutura de persistência (não é regra de negócio).
 *
 * <p>Envolve {@link java.sql.SQLException} numa exceção não-checada, para que o
 * domínio não precise declarar {@code throws SQLException} em todo lugar.
 */
public class PersistenciaException extends RuntimeException {

    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
