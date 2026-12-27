package com.dio.cliente.aplicacao.dto;

import com.dio.cliente.dominio.Cliente;
import com.dio.cliente.dominio.ConstrutorCliente;
import com.dio.cliente.dominio.DocumentoUtil;
import com.dio.cliente.dominio.Nota;
import com.dio.cliente.dominio.StatusCliente;
import org.springframework.stereotype.Component;

/**
 * Mapper entre DTOs e entidades de domínio.
 *
 * <p><b>Contraste com o projeto puro:</b> lá é uma classe utilitária com métodos
 * {@code static}; aqui é um {@code @Component} injetado pelo container do Spring.
 */
@Component
public class MapeadorCliente {

    public Cliente paraEntidade(CriarClienteRequest request) {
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

    public void aplicar(Cliente alvo, AtualizarClienteRequest request) {
        alvo.atualizarDados(
                request.nome(),
                DocumentoUtil.somenteDigitos(request.documento()),
                request.telefone(),
                request.email(),
                request.origem()
        );
    }

    public RespostaCliente paraResposta(Cliente cliente) {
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

    public RespostaNota paraResposta(Nota nota) {
        return new RespostaNota(nota.getId(), nota.getClienteId(), nota.getTexto(), nota.getCriadoEm());
    }
}
