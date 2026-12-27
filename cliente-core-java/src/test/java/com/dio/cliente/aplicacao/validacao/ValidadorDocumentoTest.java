package com.dio.cliente.aplicacao.validacao;

import com.dio.cliente.dominio.excecao.DocumentoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidadorDocumentoTest {

    private final ValidadorDocumento validador = new ValidadorDocumento();

    @Test
    void aceitaCpfValidoFormatado() {
        assertDoesNotThrow(() -> validador.validar("111.444.777-35"));
    }

    @Test
    void aceitaCpfValidoApenasDigitos() {
        assertDoesNotThrow(() -> validador.validar("11144477735"));
    }

    @Test
    void aceitaCnpjValidoFormatado() {
        assertDoesNotThrow(() -> validador.validar("11.222.333/0001-81"));
    }

    @Test
    void rejeitaCpfComDigitoVerificadorErrado() {
        assertThrows(DocumentoInvalidoException.class, () -> validador.validar("111.444.777-36"));
    }

    @Test
    void rejeitaDocumentoComTamanhoInvalido() {
        assertThrows(DocumentoInvalidoException.class, () -> validador.validar("12345"));
    }

    @Test
    void rejeitaDocumentoComDigitosRepetidos() {
        assertThrows(DocumentoInvalidoException.class, () -> validador.validar("000.000.000-00"));
    }

    @Test
    void rejeitaDocumentoVazio() {
        assertThrows(DocumentoInvalidoException.class, () -> validador.validar("  "));
    }
}
