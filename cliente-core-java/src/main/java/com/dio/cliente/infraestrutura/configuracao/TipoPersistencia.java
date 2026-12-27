package com.dio.cliente.infraestrutura.configuracao;

/**
 * Tipos de persistência suportados — usado pela {@link FabricaRepositorio}
 * para escolher a implementação concreta do repositório.
 */
public enum TipoPersistencia {
    MEMORIA,
    SQLITE;

    /** Converte um argumento de CLI/linha de comando no tipo correspondente. */
    public static TipoPersistencia de(String valor) {
        if (valor == null || valor.isBlank()) {
            return SQLITE;
        }
        return switch (valor.trim().toLowerCase()) {
            case "memoria", "memory", "mem" -> MEMORIA;
            default -> SQLITE;
        };
    }
}
