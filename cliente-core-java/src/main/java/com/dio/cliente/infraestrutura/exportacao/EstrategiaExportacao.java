package com.dio.cliente.infraestrutura.exportacao;

import com.dio.cliente.aplicacao.dto.RespostaCliente;

import java.util.List;

/**
 * Strategy (GoF) para exportação da lista de clientes.
 *
 * <p>CSV e JSON são dois algoritmos de serialização diferentes para o mesmo
 * conjunto de dados — a variação é real, por isso a interface.
 */
public interface EstrategiaExportacao {

    String exportar(List<RespostaCliente> clientes);

    /** Extensão de arquivo sugerida ("csv" ou "json"). */
    String extensao();
}
