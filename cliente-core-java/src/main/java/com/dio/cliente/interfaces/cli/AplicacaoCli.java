package com.dio.cliente.interfaces.cli;

import com.dio.cliente.aplicacao.evento.OuvinteLogEventos;
import com.dio.cliente.aplicacao.evento.PublicadorEventosDominio;
import com.dio.cliente.aplicacao.servico.ServicoCliente;
import com.dio.cliente.aplicacao.servico.ServicoClienteImpl;
import com.dio.cliente.aplicacao.servico.ServicoClienteLogging;
import com.dio.cliente.aplicacao.validacao.ValidadorDocumento;
import com.dio.cliente.infraestrutura.configuracao.FabricaRepositorio;
import com.dio.cliente.infraestrutura.configuracao.TipoPersistencia;
import com.dio.cliente.infraestrutura.persistencia.RepositorioCliente;
import com.dio.cliente.infraestrutura.persistencia.RepositorioNota;

/**
 * Ponto de entrada (Composition Root) da aplicação Java pura.
 *
 * <p>Aqui as dependências são montadas manualmente — o equivalente ao que o
 * Spring faz com o seu container de DI. Uso:
 * <pre>mvn exec:java -Dexec.args="sqlite"   // ou "memoria"</pre>
 */
public class AplicacaoCli {

    private static final String URL_SQLITE = "jdbc:sqlite:data/cliente.db";

    public static void main(String[] args) {
        TipoPersistencia tipo = TipoPersistencia.de(args.length > 0 ? args[0] : "sqlite");

        RepositorioCliente repositorioCliente = FabricaRepositorio.criarRepositorioCliente(tipo, URL_SQLITE);
        RepositorioNota repositorioNota = FabricaRepositorio.criarRepositorioNota(tipo, URL_SQLITE);

        PublicadorEventosDominio publicador = new PublicadorEventosDominio();
        publicador.registrar(new OuvinteLogEventos());

        ServicoCliente base = new ServicoClienteImpl(
                repositorioCliente, repositorioNota, new ValidadorDocumento(), publicador);
        ServicoCliente servico = new ServicoClienteLogging(base);

        System.out.println("Sistema de Gestão de Clientes");
        System.out.println("Persistência: " + tipo);
        System.out.println();

        new MenuCliente(servico).executar();
    }
}
