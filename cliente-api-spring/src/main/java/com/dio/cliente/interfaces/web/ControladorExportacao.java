package com.dio.cliente.interfaces.web;

import com.dio.cliente.aplicacao.dto.FiltroBuscaCliente;
import com.dio.cliente.aplicacao.dto.RespostaCliente;
import com.dio.cliente.aplicacao.servico.ServicoCliente;
import com.dio.cliente.infraestrutura.exportacao.EstrategiaExportacao;
import com.dio.cliente.infraestrutura.exportacao.EstrategiaExportacaoCsv;
import com.dio.cliente.infraestrutura.exportacao.EstrategiaExportacaoJson;
import com.dio.cliente.infraestrutura.exportacao.ExportadorCliente;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoint de exportação (CSV/JSON), reusando o mesmo Strategy do projeto puro.
 */
@RestController
@RequestMapping("/exportacoes")
public class ControladorExportacao {

    private final ServicoCliente servico;

    public ControladorExportacao(ServicoCliente servico) {
        this.servico = servico;
    }

    @GetMapping("/clientes")
    public ResponseEntity<String> exportar(@RequestParam(defaultValue = "csv") String formato) {
        boolean json = "json".equalsIgnoreCase(formato);
        EstrategiaExportacao estrategia = json ? new EstrategiaExportacaoJson() : new EstrategiaExportacaoCsv();
        ExportadorCliente exportador = new ExportadorCliente(estrategia);

        List<RespostaCliente> lista = servico.listar(new FiltroBuscaCliente(null, null, null));
        String conteudo = exportador.exportar(lista);

        MediaType tipo = json ? MediaType.APPLICATION_JSON : MediaType.parseMediaType("text/csv");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"clientes." + exportador.extensao() + "\"")
                .contentType(tipo)
                .body(conteudo);
    }
}
