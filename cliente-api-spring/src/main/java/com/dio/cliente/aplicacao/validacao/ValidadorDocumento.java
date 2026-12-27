package com.dio.cliente.aplicacao.validacao;

import com.dio.cliente.dominio.DocumentoUtil;
import com.dio.cliente.dominio.excecao.DocumentoInvalidoException;
import org.springframework.stereotype.Component;

/**
 * Contexto do Strategy de validação de documento.
 *
 * <p>No projeto puro era instanciado manualmente; aqui é um {@code @Component}
 * injetado no serviço. A lógica interna é a mesma.
 */
@Component
public class ValidadorDocumento {

    public void validar(String documento) {
        if (documento == null || documento.isBlank()) {
            throw new DocumentoInvalidoException("documento é obrigatório");
        }
        String digitos = DocumentoUtil.somenteDigitos(documento);

        EstrategiaValidacaoDocumento estrategia;
        if (digitos.length() == 11) {
            estrategia = new ValidadorCpf();
        } else if (digitos.length() == 14) {
            estrategia = new ValidadorCnpj();
        } else {
            throw new DocumentoInvalidoException("documento deve conter 11 (CPF) ou 14 (CNPJ) dígitos");
        }

        if (!estrategia.ehValido(digitos)) {
            throw new DocumentoInvalidoException("documento inválido");
        }
    }
}
