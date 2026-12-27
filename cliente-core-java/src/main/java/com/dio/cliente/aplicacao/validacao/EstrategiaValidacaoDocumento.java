package com.dio.cliente.aplicacao.validacao;

/**
 * Strategy (GoF) para validação de documento.
 *
 * <p>Cada tipo de documento (CPF/CNPJ) tem um algoritmo de dígitos verificadores
 * diferente — por isso a variação é real e justifica a interface. Recebe o
 * documento já normalizado (apenas dígitos).
 */
public interface EstrategiaValidacaoDocumento {

    boolean ehValido(String documentoSomenteDigitos);
}
