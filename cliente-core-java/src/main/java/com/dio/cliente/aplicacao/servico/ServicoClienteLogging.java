package com.dio.cliente.aplicacao.servico;

import com.dio.cliente.aplicacao.dto.AtualizarClienteRequest;
import com.dio.cliente.aplicacao.dto.CriarClienteRequest;
import com.dio.cliente.aplicacao.dto.CriarNotaRequest;
import com.dio.cliente.aplicacao.dto.FiltroBuscaCliente;
import com.dio.cliente.aplicacao.dto.RespostaCliente;
import com.dio.cliente.aplicacao.dto.RespostaNota;

import java.util.List;
import java.util.function.Supplier;

/**
 * Decorator (GoF): envolve o {@link ServicoCliente} adicionando log e medição
 * de tempo de cada operação, sem alterar seu comportamento.
 *
 * <p>No Spring, o mesmo efeito é obtido por interceptação/AOP
 * ({@code @Around} em um {@code @Aspect}) — um dos contrastes do estudo.
 */
public class ServicoClienteLogging implements ServicoCliente {

    private final ServicoCliente alvo;

    public ServicoClienteLogging(ServicoCliente alvo) {
        this.alvo = alvo;
    }

    @Override
    public RespostaCliente criar(CriarClienteRequest request) {
        return medir("criar", () -> alvo.criar(request));
    }

    @Override
    public RespostaCliente atualizar(Long id, AtualizarClienteRequest request) {
        return medir("atualizar", () -> alvo.atualizar(id, request));
    }

    @Override
    public RespostaCliente buscarPorId(Long id) {
        return medir("buscarPorId", () -> alvo.buscarPorId(id));
    }

    @Override
    public List<RespostaCliente> listar(FiltroBuscaCliente filtro) {
        return medir("listar", () -> alvo.listar(filtro));
    }

    @Override
    public void arquivar(Long id) {
        medirVoid("arquivar", () -> alvo.arquivar(id));
    }

    @Override
    public void reativar(Long id) {
        medirVoid("reativar", () -> alvo.reativar(id));
    }

    @Override
    public RespostaNota registrarNota(Long clienteId, CriarNotaRequest request) {
        return medir("registrarNota", () -> alvo.registrarNota(clienteId, request));
    }

    @Override
    public List<RespostaNota> listarNotas(Long clienteId) {
        return medir("listarNotas", () -> alvo.listarNotas(clienteId));
    }

    private <T> T medir(String operacao, Supplier<T> acao) {
        long inicio = System.nanoTime();
        try {
            T resultado = acao.get();
            registrar(operacao, inicio, null);
            return resultado;
        } catch (RuntimeException e) {
            registrar(operacao, inicio, e);
            throw e;
        }
    }

    private void medirVoid(String operacao, Runnable acao) {
        long inicio = System.nanoTime();
        try {
            acao.run();
            registrar(operacao, inicio, null);
        } catch (RuntimeException e) {
            registrar(operacao, inicio, e);
            throw e;
        }
    }

    private void registrar(String operacao, long inicio, RuntimeException erro) {
        long millis = (System.nanoTime() - inicio) / 1_000_000;
        if (erro == null) {
            System.out.printf("[log] %s: ok (%d ms)%n", operacao, millis);
        } else {
            System.out.printf("[log] %s: falha (%d ms) -> %s%n", operacao, millis, erro.getMessage());
        }
    }
}
