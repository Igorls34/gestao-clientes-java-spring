package com.dio.cliente.infraestrutura.exportacao;

import com.dio.cliente.aplicacao.dto.RespostaCliente;
import com.dio.cliente.dominio.StatusCliente;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExportacaoTest {

    private final RespostaCliente cliente = new RespostaCliente(
            1L, "Maria, da Silva", "11144477735", "11999998888",
            "maria@exemplo.com", "SITE", StatusCliente.ATIVO, true,
            LocalDateTime.of(2026, 1, 1, 10, 0),
            LocalDateTime.of(2026, 1, 1, 10, 0));

    @Test
    void csvContemCabecalhoEDados() {
        String csv = new EstrategiaExportacaoCsv().exportar(List.of(cliente));

        assertTrue(csv.startsWith("id,nome,documento"));
        assertTrue(csv.contains("ATIVO"));
        assertEquals("csv", new EstrategiaExportacaoCsv().extensao());
    }

    @Test
    void csvEscapaCampoComVirgula() {
        String csv = new EstrategiaExportacaoCsv().exportar(List.of(cliente));

        assertTrue(csv.contains("\"Maria, da Silva\""));
    }

    @Test
    void jsonContemCampos() {
        String json = new EstrategiaExportacaoJson().exportar(List.of(cliente));

        assertTrue(json.startsWith("[{"));
        assertTrue(json.contains("\"nome\":\"Maria, da Silva\""));
        assertTrue(json.contains("\"status\":\"ATIVO\""));
        assertEquals("json", new EstrategiaExportacaoJson().extensao());
    }

    @Test
    void exportaListaVaziaSemQuebrar() {
        assertEquals("[]", new EstrategiaExportacaoJson().exportar(List.of()));
        assertTrue(new EstrategiaExportacaoCsv().exportar(List.of()).startsWith("id,nome"));
    }
}
