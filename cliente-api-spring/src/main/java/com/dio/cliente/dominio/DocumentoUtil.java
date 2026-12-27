package com.dio.cliente.dominio;

/**
 * Utilidades de normalização de documento (idêntico ao projeto puro).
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
