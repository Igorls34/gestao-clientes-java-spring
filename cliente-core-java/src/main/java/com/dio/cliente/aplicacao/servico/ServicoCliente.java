package com.dio.cliente.aplicacao.servico;

import com.dio.cliente.aplicacao.dto.AtualizarClienteRequest;
import com.dio.cliente.aplicacao.dto.CriarClienteRequest;
import com.dio.cliente.aplicacao.dto.CriarNotaRequest;
import com.dio.cliente.aplicacao.dto.FiltroBuscaCliente;
import com.dio.cliente.aplicacao.dto.RespostaCliente;
import com.dio.cliente.aplicacao.dto.RespostaNota;

import java.util.List;

/**
 * Porta de aplicação (casos de uso do domínio de clientes).
 *
 * <p>Interface separada da implementação por dois motivos:
 * <ol>
 *   <li>permitir o {@code Decorator} (logging) na Fase 2;</li>
 *   <li>espelhar a forma como o Spring expõe o serviço.</li>
 * </ol>
 */
public interface ServicoCliente {

    RespostaCliente criar(CriarClienteRequest request);

    RespostaCliente atualizar(Long id, AtualizarClienteRequest request);

    RespostaCliente buscarPorId(Long id);

    List<RespostaCliente> listar(FiltroBuscaCliente filtro);

    void arquivar(Long id);

    void reativar(Long id);

    RespostaNota registrarNota(Long clienteId, CriarNotaRequest request);

    List<RespostaNota> listarNotas(Long clienteId);
}
