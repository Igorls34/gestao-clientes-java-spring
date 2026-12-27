package com.dio.cliente.aplicacao.dto;

import com.dio.cliente.dominio.Cliente;
import com.dio.cliente.dominio.ConstrutorCliente;
import com.dio.cliente.dominio.DocumentoUtil;
import com.dio.cliente.dominio.Nota;
import com.dio.cliente.dominio.StatusCliente;

/**
 * Mapper entre os DTOs de entrada/saída e as entidades de domínio.
 *
 * <p>No Java puro é uma classe utilitária com métodos estáticos (sem DI).
 * Na versão Spring a mesma classe vira um {@code @Component} injetável —
 * esse é um dos pontos de comparação do estudo.
 */
public final class MapeadorCliente {

    private MapeadorCliente() {
    }

    public static Cliente paraEntidade(CriarClienteRequest request) {
        StatusCliente status = request.status() != null ? request.status() : StatusCliente.LEAD;
        return new ConstrutorCliente()
                .nome(request.nome())
                .documento(DocumentoUtil.somenteDigitos(request.documento()))
                .telefone(request.telefone())
                .email(request.email())
                .origem(request.origem())
                .status(status)
                .construir();
    }

    public static void aplicar(Cliente alvo, AtualizarClienteRequest request) {
        alvo.atualizarDados(
                request.nome(),
                DocumentoUtil.somenteDigitos(request.documento()),
                request.telefone(),
                request.email(),
                request.origem()
        );
    }

    public static RespostaCliente paraResposta(Cliente cliente) {
        return new RespostaCliente(
                cliente.getId(),
                cliente.getNome(),
                cliente.getDocumento(),
                cliente.getTelefone(),
                cliente.getEmail(),
                cliente.getOrigem(),
                cliente.getStatus(),
                cliente.isAtivo(),
                cliente.getCriadoEm(),
                cliente.getAtualizadoEm()
        );
    }

    public static RespostaNota paraResposta(Nota nota) {
        return new RespostaNota(nota.getId(), nota.getClienteId(), nota.getTexto(), nota.getCriadoEm());
    }
}
