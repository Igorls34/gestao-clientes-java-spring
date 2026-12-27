package com.dio.cliente.aplicacao.servico;

import com.dio.cliente.aplicacao.dto.AtualizarClienteRequest;
import com.dio.cliente.aplicacao.dto.CriarClienteRequest;
import com.dio.cliente.aplicacao.dto.CriarNotaRequest;
import com.dio.cliente.aplicacao.dto.FiltroBuscaCliente;
import com.dio.cliente.aplicacao.dto.MapeadorCliente;
import com.dio.cliente.aplicacao.dto.RespostaCliente;
import com.dio.cliente.aplicacao.dto.RespostaNota;
import com.dio.cliente.aplicacao.evento.EventoStatusClienteAlterado;
import com.dio.cliente.aplicacao.evento.PublicadorEventosDominio;
import com.dio.cliente.aplicacao.validacao.ValidadorDocumento;
import com.dio.cliente.dominio.Cliente;
import com.dio.cliente.dominio.DocumentoUtil;
import com.dio.cliente.dominio.Nota;
import com.dio.cliente.dominio.StatusCliente;
import com.dio.cliente.dominio.excecao.ClienteNaoEncontradoException;
import com.dio.cliente.dominio.excecao.DadosInvalidosException;
import com.dio.cliente.dominio.excecao.DocumentoDuplicadoException;
import com.dio.cliente.infraestrutura.persistencia.RepositorioCliente;
import com.dio.cliente.infraestrutura.persistencia.RepositorioNota;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Implementação orquestradora dos casos de uso.
 *
 * <p>Não contém SQL, I/O ou dependência de framework — apenas regras de negócio.
 * A injeção de dependências é feita manualmente pelo construtor (no Spring isso
 * vira {@code @Autowired} automático). As dependências são as interfaces
 * (portas), nunca implementações concretas.
 */
public class ServicoClienteImpl implements ServicoCliente {

    private static final Pattern PADRAO_EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final RepositorioCliente repositorioCliente;
    private final RepositorioNota repositorioNota;
    private final ValidadorDocumento validadorDocumento;
    private final PublicadorEventosDominio publicadorEventos;

    public ServicoClienteImpl(RepositorioCliente repositorioCliente,
                              RepositorioNota repositorioNota,
                              ValidadorDocumento validadorDocumento,
                              PublicadorEventosDominio publicadorEventos) {
        this.repositorioCliente = repositorioCliente;
        this.repositorioNota = repositorioNota;
        this.validadorDocumento = validadorDocumento;
        this.publicadorEventos = publicadorEventos;
    }

    @Override
    public RespostaCliente criar(CriarClienteRequest request) {
        validarDados(request.nome(), request.documento(), request.email(), request.telefone());
        String documento = DocumentoUtil.somenteDigitos(request.documento());
        verificarDuplicidade(documento, null);
        Cliente cliente = MapeadorCliente.paraEntidade(request);
        return MapeadorCliente.paraResposta(repositorioCliente.salvar(cliente));
    }

    @Override
    public RespostaCliente atualizar(Long id, AtualizarClienteRequest request) {
        Cliente cliente = buscarEntidade(id);
        validarDados(request.nome(), request.documento(), request.email(), request.telefone());
        String documento = DocumentoUtil.somenteDigitos(request.documento());
        if (!cliente.getDocumento().equals(documento)) {
            verificarDuplicidade(documento, id);
        }
        MapeadorCliente.aplicar(cliente, request);
        alterarStatusEPublicar(cliente, request.status());
        return MapeadorCliente.paraResposta(repositorioCliente.salvar(cliente));
    }

    @Override
    public RespostaCliente buscarPorId(Long id) {
        return MapeadorCliente.paraResposta(buscarEntidade(id));
    }

    @Override
    public List<RespostaCliente> listar(FiltroBuscaCliente filtro) {
        FiltroBuscaCliente f = filtro != null ? filtro : new FiltroBuscaCliente(null, null, null);
        String termo = f.termo() == null ? "" : f.termo().trim().toLowerCase(Locale.ROOT);
        return repositorioCliente.listarTodos().stream()
                .filter(c -> termo.isEmpty() || corresponde(c, termo))
                .filter(c -> f.status() == null || c.getStatus() == f.status())
                .filter(c -> f.ativo() == null || c.isAtivo() == f.ativo())
                .map(MapeadorCliente::paraResposta)
                .toList();
    }

    @Override
    public void arquivar(Long id) {
        Cliente cliente = buscarEntidade(id);
        cliente.arquivar();
        repositorioCliente.salvar(cliente);
    }

    @Override
    public void reativar(Long id) {
        Cliente cliente = buscarEntidade(id);
        cliente.reativar();
        repositorioCliente.salvar(cliente);
    }

    @Override
    public RespostaNota registrarNota(Long clienteId, CriarNotaRequest request) {
        buscarEntidade(clienteId); // garante que o cliente existe
        String texto = request.texto() == null ? "" : request.texto().trim();
        if (texto.isEmpty()) {
            throw new DadosInvalidosException("texto da nota é obrigatório");
        }
        Nota nota = repositorioNota.salvar(Nota.nova(clienteId, texto));
        return MapeadorCliente.paraResposta(nota);
    }

    @Override
    public List<RespostaNota> listarNotas(Long clienteId) {
        buscarEntidade(clienteId);
        return repositorioNota.listarPorCliente(clienteId).stream()
                .map(MapeadorCliente::paraResposta)
                .toList();
    }

    private Cliente buscarEntidade(Long id) {
        if (id == null) {
            throw new ClienteNaoEncontradoException("cliente não encontrado");
        }
        return repositorioCliente.buscarPorId(id)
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
        repositorioCliente.buscarPorDocumento(documento)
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
            publicadorEventos.publicar(new EventoStatusClienteAlterado(
                    cliente.getId(), cliente.getNome(), anterior, cliente.getStatus(), null));
        }
    }

    private void validarDados(String nome, String documento, String email, String telefone) {
        if (nome == null || nome.isBlank()) {
            throw new DadosInvalidosException("nome é obrigatório");
        }
        validadorDocumento.validar(documento);
        validarEmail(email);
        validarTelefone(telefone);
    }

    private void validarEmail(String email) {
        if (email != null && !email.isBlank() && !PADRAO_EMAIL.matcher(email).matches()) {
            throw new DadosInvalidosException("e-mail inválido");
        }
    }

    private void validarTelefone(String telefone) {
        if (telefone != null && !telefone.isBlank()) {
            String digitos = DocumentoUtil.somenteDigitos(telefone);
            if (digitos.length() < 10) {
                throw new DadosInvalidosException("telefone inválido");
            }
        }
    }
}
