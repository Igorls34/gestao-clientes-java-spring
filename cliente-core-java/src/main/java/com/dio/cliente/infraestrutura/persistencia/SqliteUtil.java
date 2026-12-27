package com.dio.cliente.infraestrutura.persistencia;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Pequeno apoio para os repositórios SQLite: abrir conexão e garantir que o
 * diretório do arquivo do banco exista (o driver não cria diretórios pai).
 */
final class SqliteUtil {

    private SqliteUtil() {
    }

    static Connection abrirConexao(String url) throws SQLException {
        return DriverManager.getConnection(url);
    }

    static void garantirDiretorio(String url) {
        String prefixo = "jdbc:sqlite:";
        if (!url.startsWith(prefixo)) {
            return;
        }
        Path arquivo = Path.of(url.substring(prefixo.length()));
        Path pai = arquivo.getParent();
        if (pai != null) {
            try {
                Files.createDirectories(pai);
            } catch (IOException e) {
                throw new PersistenciaException("não foi possível criar o diretório do banco de dados", e);
            }
        }
    }
}
