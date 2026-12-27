package com.dio.cliente.aplicacao.validacao;

/**
 * Validação de CPF (11 dígitos, com dígitos verificadores) — idêntico ao puro.
 */
public class ValidadorCpf implements EstrategiaValidacaoDocumento {

    private static final int[] PESOS_PRIMEIRO = {10, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] PESOS_SEGUNDO = {11, 10, 9, 8, 7, 6, 5, 4, 3, 2};

    @Override
    public boolean ehValido(String documento) {
        if (documento == null || documento.length() != 11 || todosDigitosIguais(documento)) {
            return false;
        }
        int primeiro = calcularDigito(documento.substring(0, 9), PESOS_PRIMEIRO);
        int segundo = calcularDigito(documento.substring(0, 10), PESOS_SEGUNDO);
        return documento.equals(documento.substring(0, 9) + primeiro + segundo);
    }

    private int calcularDigito(String base, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < base.length(); i++) {
            soma += Character.getNumericValue(base.charAt(i)) * pesos[i];
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    private boolean todosDigitosIguais(String documento) {
        char primeiro = documento.charAt(0);
        for (int i = 1; i < documento.length(); i++) {
            if (documento.charAt(i) != primeiro) {
                return false;
            }
        }
        return true;
    }
}
