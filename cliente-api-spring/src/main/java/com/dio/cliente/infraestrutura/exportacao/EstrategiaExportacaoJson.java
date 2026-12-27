package com.dio.cliente.infraestrutura.exportacao;

import com.dio.cliente.aplicacao.dto.RespostaCliente;

import java.util.List;

/**
 * Exportação JSON feita à mão — idêntica ao projeto puro.
 *
 * <p>Mantida de propósito para comparar: aqui o Spring já tem Jackson de graça
 * (nos endpoints REST), mas o recurso de "exportar arquivo" usa o mesmo Strategy.
 */
public class EstrategiaExportacaoJson implements EstrategiaExportacao {

    @Override
    public String exportar(List<RespostaCliente> clientes) {
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        for (int i = 0; i < clientes.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            RespostaCliente c = clientes.get(i);
            sb.append('{')
                    .append("\"id\":").append(c.id() == null ? "null" : c.id()).append(',')
                    .append("\"nome\":").append(textoJson(c.nome())).append(',')
                    .append("\"documento\":").append(textoJson(c.documento())).append(',')
                    .append("\"telefone\":").append(textoJson(c.telefone())).append(',')
                    .append("\"email\":").append(textoJson(c.email())).append(',')
                    .append("\"origem\":").append(textoJson(c.origem())).append(',')
                    .append("\"status\":").append(textoJson(c.status() == null ? null : c.status().name())).append(',')
                    .append("\"ativo\":").append(c.ativo()).append(',')
                    .append("\"criadoEm\":").append(textoJson(String.valueOf(c.criadoEm()))).append(',')
                    .append("\"atualizadoEm\":").append(textoJson(String.valueOf(c.atualizadoEm())))
                    .append('}');
        }
        sb.append(']');
        return sb.toString();
    }

    @Override
    public String extensao() {
        return "json";
    }

    private String textoJson(String valor) {
        if (valor == null) {
            return "null";
        }
        String escapado = valor
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
        return "\"" + escapado + "\"";
    }
}
