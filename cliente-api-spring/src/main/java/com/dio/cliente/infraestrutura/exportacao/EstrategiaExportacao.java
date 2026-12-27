package com.dio.cliente.infraestrutura.exportacao;

import com.dio.cliente.aplicacao.dto.RespostaCliente;

import java.util.List;

/**
 * Strategy (GoF) para exportação — idêntico ao projeto puro.
 */
public interface EstrategiaExportacao {

    String exportar(List<RespostaCliente> clientes);

    String extensao();
}
