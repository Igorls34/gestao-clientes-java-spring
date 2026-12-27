package com.dio.cliente.aplicacao.servico;

import com.dio.cliente.aplicacao.dto.AtualizarClienteRequest;
import com.dio.cliente.aplicacao.dto.CriarClienteRequest;
import com.dio.cliente.aplicacao.dto.CriarNotaRequest;
import com.dio.cliente.aplicacao.dto.FiltroBuscaCliente;
import com.dio.cliente.aplicacao.dto.MapeadorCliente;
import com.dio.cliente.aplicacao.dto.RespostaCliente;
import com.dio.cliente.aplicacao.dto.RespostaNota;
import com.dio.cliente.aplicacao.evento.EventoStatusClienteAlterado;
import com.dio.cliente.aplicacao.validacao.ValidadorDocumento;
import com.dio.cliente.dominio.Cliente;
import com.dio.cliente.dominio.DocumentoUtil;
import com.dio.cliente.dominio.Nota;
import com.dio.cliente.dominio.StatusCliente;
import com.dio.cliente.dominio.excecao.ClienteNaoEncontradoException;
import com.dio.cliente.dominio.excecao.DadosInvalidosException;
import com.dio.cliente.dominio.excecao.DocumentoDuplicadoException;
import com.dio.cliente.infraestrutura.persistencia.ClienteRepository;
import com.dio.cliente.infraestrutura.persistencia.NotaRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/**
 * Casos de uso do domínio de clientes — a lógica de negócio é <b>a mesma</b> do
 * projeto puro ({@code ServicoClienteImpl}).
 *
 * <p><b>Contraste:</b> aqui não há interface + Decorator manual: o Spring injeta
 * as dependências pelo construtor, gerencia as transações via {@code @Transactional}
 * e publica eventos via {@code ApplicationEventPublisher}.
 */
@Service
@Transactional(readOnly = true)
public class ServicoCliente {

    private final ClienteRepository clienteRepository;
    private final NotaRepository notaRepository;
    private final ValidadorDocumento validadorDocumento;
    private final MapeadorCliente mapeador;
    private final ApplicationEventPublisher publicador;

    public ServicoCliente(ClienteRepository clienteRepository,
                          NotaRepository notaRepository,
                          ValidadorDocumento validadorDocumento,
                          MapeadorCliente mapeador,
                          ApplicationEventPublisher publicador) {
        this.clienteRepository = clienteRepository;
        this.notaRepository = notaRepository;
        this.validadorDocumento = validadorDocumento;
        this.mapeador = mapeador;
        this.publicador = publicador;
    }

    @Transactional
    public RespostaCliente criar(CriarClienteRequest request) {
        validadorDocumento.validar(request.documento());
        String documento = DocumentoUtil.somenteDigitos(request.documento());
        verificarDuplicidade(documento, null);
        Cliente cliente = mapeador.paraEntidade(request);
        return mapeador.paraResposta(clienteRepository.save(cliente));
    }

    @Transactional
    public RespostaCliente atualizar(Long id, AtualizarClienteRequest request) {
        Cliente cliente = buscarEntidade(id);
        validadorDocumento.validar(request.documento());
        String documento = DocumentoUtil.somenteDigitos(request.documento());
        if (!cliente.getDocumento().equals(documento)) {
            verificarDuplicidade(documento, id);
        }
        mapeador.aplicar(cliente, request);
        alterarStatusEPublicar(cliente, request.status());
        return mapeador.paraResposta(clienteRepository.save(cliente));
    }

    public RespostaCliente buscarPorId(Long id) {
        return mapeador.paraResposta(buscarEntidade(id));
    }

    public List<RespostaCliente> listar(FiltroBuscaCliente filtro) {
        FiltroBuscaCliente f = filtro != null ? filtro : new FiltroBuscaCliente(null, null, null);
        String termo = f.termo() == null ? "" : f.termo().trim().toLowerCase(Locale.ROOT);
        return clienteRepository.findAll().stream()
                .filter(c -> termo.isEmpty() || corresponde(c, termo))
                .filter(c -> f.status() == null || c.getStatus() == f.status())
                .filter(c -> f.ativo() == null || c.isAtivo() == f.ativo())
                .map(mapeador::paraResposta)
                .toList();
    }

    @Transactional
    public void arquivar(Long id) {
        Cliente cliente = buscarEntidade(id);
        cliente.arquivar();
        clienteRepository.save(cliente);
    }

    @Transactional
    public void reativar(Long id) {
        Cliente cliente = buscarEntidade(id);
        cliente.reativar();
        clienteRepository.save(cliente);
    }

    @Transactional
    public RespostaNota registrarNota(Long clienteId, CriarNotaRequest request) {
        buscarEntidade(clienteId);
        String texto = request.texto() == null ? "" : request.texto().trim();
        if (texto.isEmpty()) {
            throw new DadosInvalidosException("texto da nota é obrigatório");
        }
        Nota nota = notaRepository.save(Nota.nova(clienteId, texto));
        return mapeador.paraResposta(nota);
    }

    public List<RespostaNota> listarNotas(Long clienteId) {
        buscarEntidade(clienteId);
        return notaRepository.findByClienteId(clienteId).stream()
                .map(mapeador::paraResposta)
                .toList();
    }

    private Cliente buscarEntidade(Long id) {
        if (id == null) {
            throw new ClienteNaoEncontradoException("cliente não encontrado");
        }
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ClienteNaoEncontradoException("cliente não encontrado com id " + id));
    }

    private boolean corresponde(Cliente cliente, String termo) {
        return contem(cliente.getNome(), termo)
                || contem(cliente.getDocumento(), termo)
                || contem(cliente.getTelefone(), termo)
                || contem(cliente.getEmail(), termo);
    }

    private boolean contem(String campo, String termo) {
        return campo != null && campo.toLowerCase(Locale.ROOT).contains(termo);
    }

    private void verificarDuplicidade(String documento, Long idIgnorar) {
        clienteRepository.findByDocumento(documento)
                .filter(existente -> idIgnorar == null || !existente.getId().equals(idIgnorar))
                .ifPresent(existente -> {
                    throw new DocumentoDuplicadoException("já existe cliente com o documento " + documento);
                });
    }

    private void alterarStatusEPublicar(Cliente cliente, StatusCliente novoStatus) {
        if (novoStatus == null) {
            return;
        }
        StatusCliente anterior = cliente.getStatus();
        cliente.alterarStatus(novoStatus);
        if (anterior != cliente.getStatus()) {
            publicador.publishEvent(new EventoStatusClienteAlterado(
                    cliente.getId(), cliente.getNome(), anterior, cliente.getStatus(), null));
        }
    }
}
