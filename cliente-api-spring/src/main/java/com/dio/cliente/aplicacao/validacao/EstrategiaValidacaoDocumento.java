package com.dio.cliente.aplicacao.validacao;

/**
 * Strategy (GoF) para validação de documento — idêntico ao projeto puro.
 */
public interface EstrategiaValidacaoDocumento {

    boolean ehValido(String documentoSomenteDigitos);
}
