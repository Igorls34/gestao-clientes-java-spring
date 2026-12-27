package com.dio.cliente.dominio;

/**
 * Utilidades de normalização de documento (CPF/CNPJ).
 *
 * <p>O documento é tratado como um identificador canônico: armazenamos apenas os
 * dígitos, ignorando pontuação ({@code "111.444.777-35" -> "11144477735"}).
 * A formatação para exibição é responsabilidade da camada de apresentação.
 */
public final class DocumentoUtil {

    private DocumentoUtil() {
    }

    public static String somenteDigitos(String documento) {
        if (documento == null) {
            return null;
        }
        return documento.replaceAll("\\D", "");
    }
}
