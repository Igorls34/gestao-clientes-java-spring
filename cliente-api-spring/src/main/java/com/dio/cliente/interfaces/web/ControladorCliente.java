package com.dio.cliente.interfaces.web;

import com.dio.cliente.aplicacao.dto.AtualizarClienteRequest;
import com.dio.cliente.aplicacao.dto.CriarClienteRequest;
import com.dio.cliente.aplicacao.dto.CriarNotaRequest;
import com.dio.cliente.aplicacao.dto.FiltroBuscaCliente;
import com.dio.cliente.aplicacao.dto.RespostaCliente;
import com.dio.cliente.aplicacao.dto.RespostaNota;
import com.dio.cliente.aplicacao.servico.ServicoCliente;
import com.dio.cliente.dominio.StatusCliente;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Camada web (REST). Só traduz HTTP <-> DTO e delega ao serviço — zero regra de
 * negócio aqui (a mesma diretriz do CLI no projeto puro).
 */
@RestController
@RequestMapping("/clientes")
public class ControladorCliente {

    private final ServicoCliente servico;

    public ControladorCliente(ServicoCliente servico) {
        this.servico = servico;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RespostaCliente criar(@Valid @RequestBody CriarClienteRequest request) {
        return servico.criar(request);
    }

    @PutMapping("/{id}")
    public RespostaCliente atualizar(@PathVariable Long id, @Valid @RequestBody AtualizarClienteRequest request) {
        return servico.atualizar(id, request);
    }

    @GetMapping("/{id}")
    public RespostaCliente buscarPorId(@PathVariable Long id) {
        return servico.buscarPorId(id);
    }

    @GetMapping
    public List<RespostaCliente> listar(
            @RequestParam(required = false) String termo,
            @RequestParam(required = false) StatusCliente status,
            @RequestParam(required = false) Boolean ativo) {
        return servico.listar(new FiltroBuscaCliente(termo, status, ativo));
    }

    @PostMapping("/{id}/arquivar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void arquivar(@PathVariable Long id) {
        servico.arquivar(id);
    }

    @PostMapping("/{id}/reativar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reativar(@PathVariable Long id) {
        servico.reativar(id);
    }

    @PostMapping("/{id}/notas")
    @ResponseStatus(HttpStatus.CREATED)
    public RespostaNota registrarNota(@PathVariable Long id, @Valid @RequestBody CriarNotaRequest request) {
        return servico.registrarNota(id, request);
    }

    @GetMapping("/{id}/notas")
    public List<RespostaNota> listarNotas(@PathVariable Long id) {
        return servico.listarNotas(id);
    }
}
