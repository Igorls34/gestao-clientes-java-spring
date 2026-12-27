package com.dio.cliente.infraestrutura.configuracao;

import com.dio.cliente.infraestrutura.persistencia.RepositorioCliente;
import com.dio.cliente.infraestrutura.persistencia.RepositorioClienteEmMemoria;
import com.dio.cliente.infraestrutura.persistencia.RepositorioClienteJdbc;
import com.dio.cliente.infraestrutura.persistencia.RepositorioNota;
import com.dio.cliente.infraestrutura.persistencia.RepositorioNotaEmMemoria;
import com.dio.cliente.infraestrutura.persistencia.RepositorioNotaJdbc;

/**
 * Factory (GoF): centraliza a criação dos repositórios conforme a configuração.
 *
 * <p>O restante da aplicação só conhece as interfaces {@code RepositorioCliente}
 * e {@code RepositorioNota}; a decisão de <em>qual</em> implementação usar fica
 * isolada aqui. Trocar SQLite por outro banco = trocar só esta classe.
 */
public final class FabricaRepositorio {

    private FabricaRepositorio() {
    }

    public static RepositorioCliente criarRepositorioCliente(TipoPersistencia tipo, String urlSqlite) {
        return switch (tipo) {
            case MEMORIA -> new RepositorioClienteEmMemoria();
            case SQLITE -> new RepositorioClienteJdbc(urlSqlite);
        };
    }

    public static RepositorioNota criarRepositorioNota(TipoPersistencia tipo, String urlSqlite) {
        return switch (tipo) {
            case MEMORIA -> new RepositorioNotaEmMemoria();
            case SQLITE -> new RepositorioNotaJdbc(urlSqlite);
        };
    }
}
