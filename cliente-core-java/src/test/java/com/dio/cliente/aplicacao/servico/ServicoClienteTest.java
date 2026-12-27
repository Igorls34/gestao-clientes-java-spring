package com.dio.cliente.aplicacao.servico;

import com.dio.cliente.aplicacao.dto.AtualizarClienteRequest;
import com.dio.cliente.aplicacao.dto.CriarClienteRequest;
import com.dio.cliente.aplicacao.dto.CriarNotaRequest;
import com.dio.cliente.aplicacao.dto.FiltroBuscaCliente;
import com.dio.cliente.aplicacao.dto.RespostaCliente;
import com.dio.cliente.aplicacao.dto.RespostaNota;
import com.dio.cliente.aplicacao.evento.EventoStatusClienteAlterado;
import com.dio.cliente.aplicacao.evento.PublicadorEventosDominio;
import com.dio.cliente.aplicacao.validacao.ValidadorDocumento;
import com.dio.cliente.dominio.StatusCliente;
import com.dio.cliente.dominio.excecao.ClienteNaoEncontradoException;
import com.dio.cliente.dominio.excecao.DocumentoDuplicadoException;
import com.dio.cliente.dominio.excecao.DocumentoInvalidoException;
import com.dio.cliente.dominio.excecao.OperacaoInvalidaException;
import com.dio.cliente.infraestrutura.persistencia.RepositorioClienteEmMemoria;
import com.dio.cliente.infraestrutura.persistencia.RepositorioNotaEmMemoria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServicoClienteTest {

    private RepositorioClienteEmMemoria repositorioCliente;
    private RepositorioNotaEmMemoria repositorioNota;
    private PublicadorEventosDominio publicador;
    private ServicoCliente servico;

    @BeforeEach
    void setUp() {
        repositorioCliente = new RepositorioClienteEmMemoria();
        repositorioNota = new RepositorioNotaEmMemoria();
        publicador = new PublicadorEventosDominio();
        servico = new ServicoClienteImpl(
                repositorioCliente, repositorioNota, new ValidadorDocumento(), publicador);
    }

    private CriarClienteRequest request(String nome, String documento) {
        return new CriarClienteRequest(nome, documento, "11999998888", "cliente@exemplo.com", "SITE", StatusCliente.LEAD);
    }

    @Test
    void deveCriarClienteComIdEDefaults() {
        RespostaCliente resposta = servico.criar(request("Maria Silva", "111.444.777-35"));

        assertNotNull(resposta.id());
        assertEquals("Maria Silva", resposta.nome());
        assertEquals("11144477735", resposta.documento());
        assertEquals(StatusCliente.LEAD, resposta.status());
        assertTrue(resposta.ativo());
        assertNotNull(resposta.criadoEm());
    }

    @Test
    void deveAceitarDocumentoCnpj() {
        RespostaCliente resposta = servico.criar(request("Empresa X", "11.222.333/0001-81"));
        assertEquals("11222333000181", resposta.documento());
    }

    @Test
    void naoDevePermitirDocumentoDuplicado() {
        servico.criar(request("Maria", "111.444.777-35"));
        assertThrows(DocumentoDuplicadoException.class,
                () -> servico.criar(request("João", "111.444.777-35")));
    }

    @Test
    void naoDevePermitirDocumentoInvalido() {
        assertThrows(DocumentoInvalidoException.class,
                () -> servico.criar(request("Maria", "111.444.777-36")));
    }

    @Test
    void deveLancarExcecaoAoBuscarClienteInexistente() {
        assertThrows(ClienteNaoEncontradoException.class, () -> servico.buscarPorId(999L));
    }

    @Test
    void deveAtualizarDadosCadastrais() {
        RespostaCliente criado = servico.criar(request("Maria", "111.444.777-35"));

        RespostaCliente atualizado = servico.atualizar(criado.id(),
                new AtualizarClienteRequest("Maria S. Silva", "111.444.777-35",
                        "11999997777", "maria@nova.com", "INDICACAO", StatusCliente.LEAD));

        assertEquals("Maria S. Silva", atualizado.nome());
        assertEquals("maria@nova.com", atualizado.email());
    }

    @Test
    void devePublicarEventoAoMudarStatusLeadParaAtivo() {
        RespostaCliente criado = servico.criar(request("Maria", "111.444.777-35"));
        List<EventoStatusClienteAlterado> eventos = new ArrayList<>();
        publicador.registrar(eventos::add);

        servico.atualizar(criado.id(),
                new AtualizarClienteRequest("Maria", "111.444.777-35", null, null, "SITE", StatusCliente.ATIVO));

        assertEquals(1, eventos.size());
        assertEquals(StatusCliente.LEAD, eventos.get(0).statusAnterior());
        assertEquals(StatusCliente.ATIVO, eventos.get(0).statusNovo());
        assertEquals(criado.id(), eventos.get(0).clienteId());
    }

    @Test
    void naoDevePublicarEventoSemMudancaDeStatus() {
        RespostaCliente criado = servico.criar(request("Maria", "111.444.777-35"));
        List<EventoStatusClienteAlterado> eventos = new ArrayList<>();
        publicador.registrar(eventos::add);

        servico.atualizar(criado.id(),
                new AtualizarClienteRequest("Maria", "111.444.777-35", null, null, "SITE", StatusCliente.LEAD));

        assertTrue(eventos.isEmpty());
    }

    @Test
    void deveArquivarEReativar() {
        RespostaCliente criado = servico.criar(request("Maria", "111.444.777-35"));

        servico.arquivar(criado.id());
        assertFalse(servico.buscarPorId(criado.id()).ativo());

        servico.reativar(criado.id());
        assertTrue(servico.buscarPorId(criado.id()).ativo());
    }

    @Test
    void deveLancarExcecaoAoArquivarClienteJaArquivado() {
        RespostaCliente criado = servico.criar(request("Maria", "111.444.777-35"));
        servico.arquivar(criado.id());
        assertThrows(OperacaoInvalidaException.class, () -> servico.arquivar(criado.id()));
    }

    @Test
    void deveRegistrarEListarNotas() {
        RespostaCliente criado = servico.criar(request("Maria", "111.444.777-35"));

        servico.registrarNota(criado.id(), new CriarNotaRequest("Ligar na segunda-feira"));
        servico.registrarNota(criado.id(), new CriarNotaRequest("Enviar proposta"));

        List<RespostaNota> notas = servico.listarNotas(criado.id());
        assertEquals(2, notas.size());
        assertEquals("Ligar na segunda-feira", notas.get(0).texto());
    }

    @Test
    void deveListarComFiltroDeTermoEStatus() {
        servico.criar(request("Ana Souza", "111.444.777-35"));
        RespostaCliente joao = servico.criar(new CriarClienteRequest(
                "João Pereira", "11.222.333/0001-81", "21988887777", "joao@empresa.com", "INDICACAO", StatusCliente.ATIVO));

        List<RespostaCliente> porTermo = servico.listar(new FiltroBuscaCliente("joão", null, null));
        assertEquals(1, porTermo.size());
        assertEquals(joao.id(), porTermo.get(0).id());

        List<RespostaCliente> porStatus = servico.listar(new FiltroBuscaCliente(null, StatusCliente.ATIVO, null));
        assertEquals(1, porStatus.size());
        assertEquals("João Pereira", porStatus.get(0).nome());
    }
}
