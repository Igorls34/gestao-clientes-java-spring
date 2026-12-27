package com.dio.cliente.infraestrutura.exportacao;

import com.dio.cliente.aplicacao.dto.RespostaCliente;

import java.util.List;

/**
 * Exportação CSV feita à mão, com escape correto de vírgulas/aspas/quebras de linha.
 */
public class EstrategiaExportacaoCsv implements EstrategiaExportacao {

    private static final String CABECALHO =
            "id,nome,documento,telefone,email,origem,status,ativo,criadoEm,atualizadoEm";

    @Override
    public String exportar(List<RespostaCliente> clientes) {
        StringBuilder sb = new StringBuilder(CABECALHO).append('\n');
        for (RespostaCliente c : clientes) {
            sb.append(c.id()).append(',')
                    .append(escapar(c.nome())).append(',')
                    .append(escapar(c.documento())).append(',')
                    .append(escapar(c.telefone())).append(',')
                    .append(escapar(c.email())).append(',')
                    .append(escapar(c.origem())).append(',')
                    .append(c.status()).append(',')
                    .append(c.ativo()).append(',')
                    .append(escapar(String.valueOf(c.criadoEm()))).append(',')
                    .append(escapar(String.valueOf(c.atualizadoEm())))
                    .append('\n');
        }
        return sb.toString();
    }

    @Override
    public String extensao() {
        return "csv";
    }

    private String escapar(String valor) {
        if (valor == null) {
            return "";
        }
        if (valor.contains(",") || valor.contains("\"") || valor.contains("\n") || valor.contains("\r")) {
            return "\"" + valor.replace("\"", "\"\"") + "\"";
        }
        return valor;
    }
}
