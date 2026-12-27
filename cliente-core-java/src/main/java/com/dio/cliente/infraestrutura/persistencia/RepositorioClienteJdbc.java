package com.dio.cliente.infraestrutura.persistencia;

import com.dio.cliente.dominio.Cliente;
import com.dio.cliente.dominio.ConstrutorCliente;
import com.dio.cliente.dominio.StatusCliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC pura (SQLite) do repositório de clientes.
 *
 * <p>Nada de ORM: SQL e mapeamento {@code ResultSet -> Cliente} feitos à mão.
 * Cada operação abre/fecha a própria conexão (aceitável para o estudo; em
 * produção usaríamos um pool). Datas são gravadas como texto ISO-8601.
 */
public class RepositorioClienteJdbc implements RepositorioCliente {

    private final String url;

    public RepositorioClienteJdbc(String url) {
        this.url = url;
        SqliteUtil.garantirDiretorio(url);
        criarTabelaSeNecessario();
    }

    private void criarTabelaSeNecessario() {
        String sql = """
                CREATE TABLE IF NOT EXISTS cliente (
                    id             INTEGER PRIMARY KEY AUTOINCREMENT,
                    nome           TEXT NOT NULL,
                    documento      TEXT NOT NULL UNIQUE,
                    telefone       TEXT,
                    email          TEXT,
                    origem         TEXT,
                    status         TEXT NOT NULL,
                    ativo          INTEGER NOT NULL,
                    criado_em      TEXT NOT NULL,
                    atualizado_em  TEXT NOT NULL
                )
                """;
        try (Connection c = SqliteUtil.abrirConexao(url); Statement s = c.createStatement()) {
            s.execute(sql);
        } catch (SQLException e) {
            throw new PersistenciaException("não foi possível inicializar o banco de dados", e);
        }
    }

    @Override
    public Cliente salvar(Cliente cliente) {
        return cliente.getId() == null ? inserir(cliente) : atualizar(cliente);
    }

    @Override
    public Optional<Cliente> buscarPorId(Long id) {
        String sql = "SELECT * FROM cliente WHERE id = ?";
        try (Connection c = SqliteUtil.abrirConexao(url);
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("erro ao buscar cliente por id", e);
        }
    }

    @Override
    public Optional<Cliente> buscarPorDocumento(String documento) {
        String sql = "SELECT * FROM cliente WHERE documento = ?";
        try (Connection c = SqliteUtil.abrirConexao(url);
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, documento);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("erro ao buscar cliente por documento", e);
        }
    }

    @Override
    public List<Cliente> listarTodos() {
        String sql = "SELECT * FROM cliente ORDER BY id";
        List<Cliente> resultado = new ArrayList<>();
        try (Connection c = SqliteUtil.abrirConexao(url);
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.add(mapear(rs));
            }
            return resultado;
        } catch (SQLException e) {
            throw new PersistenciaException("erro ao listar clientes", e);
        }
    }

    private Cliente inserir(Cliente cliente) {
        String sql = """
                INSERT INTO cliente (nome, documento, telefone, email, origem, status, ativo, criado_em, atualizado_em)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection c = SqliteUtil.abrirConexao(url);
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(ps, cliente);
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    cliente.definirId(chaves.getLong(1));
                }
            }
            return cliente;
        } catch (SQLException e) {
            throw new PersistenciaException("erro ao inserir cliente", e);
        }
    }

    private Cliente atualizar(Cliente cliente) {
        String sql = """
                UPDATE cliente SET nome = ?, documento = ?, telefone = ?, email = ?,
                                   origem = ?, status = ?, ativo = ?, criado_em = ?, atualizado_em = ?
                WHERE id = ?
                """;
        try (Connection c = SqliteUtil.abrirConexao(url);
             PreparedStatement ps = c.prepareStatement(sql)) {
            preencher(ps, cliente);
            ps.setLong(10, cliente.getId());
            ps.executeUpdate();
            return cliente;
        } catch (SQLException e) {
            throw new PersistenciaException("erro ao atualizar cliente", e);
        }
    }

    private void preencher(PreparedStatement ps, Cliente cliente) throws SQLException {
        ps.setString(1, cliente.getNome());
        ps.setString(2, cliente.getDocumento());
        ps.setString(3, cliente.getTelefone());
        ps.setString(4, cliente.getEmail());
        ps.setString(5, cliente.getOrigem());
        ps.setString(6, cliente.getStatus().name());
        ps.setInt(7, cliente.isAtivo() ? 1 : 0);
        ps.setString(8, cliente.getCriadoEm().toString());
        ps.setString(9, cliente.getAtualizadoEm().toString());
    }

    private Cliente mapear(ResultSet rs) throws SQLException {
        Cliente cliente = new ConstrutorCliente()
                .nome(rs.getString("nome"))
                .documento(rs.getString("documento"))
                .telefone(rs.getString("telefone"))
                .email(rs.getString("email"))
                .origem(rs.getString("origem"))
                .status(StatusCliente.valueOf(rs.getString("status")))
                .ativo(rs.getInt("ativo") == 1)
                .criadoEm(LocalDateTime.parse(rs.getString("criado_em")))
                .atualizadoEm(LocalDateTime.parse(rs.getString("atualizado_em")))
                .construir();
        cliente.definirId(rs.getLong("id"));
        return cliente;
    }
}
