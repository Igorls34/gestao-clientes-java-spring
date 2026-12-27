package com.dio.cliente.interfaces.web;

import com.dio.cliente.dominio.excecao.ClienteNaoEncontradoException;
import com.dio.cliente.dominio.excecao.DadosInvalidosException;
import com.dio.cliente.dominio.excecao.DocumentoDuplicadoException;
import com.dio.cliente.dominio.excecao.DocumentoInvalidoException;
import com.dio.cliente.dominio.excecao.ExcecaoDominio;
import com.dio.cliente.dominio.excecao.OperacaoInvalidaException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tratamento global de erros.
 *
 * <p><b>Contraste com o projeto puro:</b> lá cada erro era capturado por
 * {@code try/catch} no CLI e impresso na tela. Aqui o {@code @RestControllerAdvice}
 * converte exceções de domínio em respostas HTTP com o status correto.
 */
@RestControllerAdvice
public class TratadorExcecoesGlobal {

    @ExceptionHandler(ClienteNaoEncontradoException.class)
    public ResponseEntity<RespostaErro> clienteNaoEncontrado(ClienteNaoEncontradoException e) {
        return resposta(HttpStatus.NOT_FOUND, e);
    }

    @ExceptionHandler(DocumentoDuplicadoException.class)
    public ResponseEntity<RespostaErro> documentoDuplicado(DocumentoDuplicadoException e) {
        return resposta(HttpStatus.CONFLICT, e);
    }

    @ExceptionHandler(DocumentoInvalidoException.class)
    public ResponseEntity<RespostaErro> documentoInvalido(DocumentoInvalidoException e) {
        return resposta(HttpStatus.BAD_REQUEST, e);
    }

    @ExceptionHandler(OperacaoInvalidaException.class)
    public ResponseEntity<RespostaErro> operacaoInvalida(OperacaoInvalidaException e) {
        return resposta(HttpStatus.CONFLICT, e);
    }

    @ExceptionHandler(DadosInvalidosException.class)
    public ResponseEntity<RespostaErro> dadosInvalidos(DadosInvalidosException e) {
        return resposta(HttpStatus.BAD_REQUEST, e);
    }

    /** Captura genérica para qualquer outro erro de domínio. */
    @ExceptionHandler(ExcecaoDominio.class)
    public ResponseEntity<RespostaErro> excecaoDominio(ExcecaoDominio e) {
        return resposta(HttpStatus.BAD_REQUEST, e);
    }

    /** Erros de Bean Validation (@Valid) — devolve os campos inválidos. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<RespostaErro> validacao(MethodArgumentNotValidException e) {
        Map<String, String> campos = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(erro ->
                campos.put(erro.getField(), erro.getDefaultMessage()));
        RespostaErro corpo = new RespostaErro(
                Instant.now(), HttpStatus.BAD_REQUEST.value(), "Validação falhou", "Há campos inválidos", campos);
        return ResponseEntity.badRequest().body(corpo);
    }

    private ResponseEntity<RespostaErro> resposta(HttpStatus status, ExcecaoDominio e) {
        RespostaErro corpo = new RespostaErro(
                Instant.now(), status.value(), status.getReasonPhrase(), e.getMessage(), Map.of());
        return ResponseEntity.status(status).body(corpo);
    }
}
