package com.dio.cliente.infraestrutura.exportacao;

import com.dio.cliente.aplicacao.dto.RespostaCliente;

import java.util.List;

/**
 * Contexto do Strategy de exportação: guarda a estratégia ativa e delega a ela.
 * Permite trocar CSV/JSON em tempo de execução sem alterar o chamador.
 */
public class ExportadorCliente {

    private EstrategiaExportacao estrategia;

    public ExportadorCliente(EstrategiaExportacao estrategia) {
        this.estrategia = estrategia;
    }

    public void trocarEstrategia(EstrategiaExportacao estrategia) {
        this.estrategia = estrategia;
    }

    public String exportar(List<RespostaCliente> clientes) {
        return estrategia.exportar(clientes);
    }

    public String extensao() {
        return estrategia.extensao();
    }
}
