package com.dio.cliente.infraestrutura.persistencia;

import com.dio.cliente.dominio.Nota;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RepositorioNotaJdbc implements RepositorioNota {

    private final String url;

    public RepositorioNotaJdbc(String url) {
        this.url = url;
        SqliteUtil.garantirDiretorio(url);
        criarTabelaSeNecessario();
    }

    private void criarTabelaSeNecessario() {
        String sql = """
                CREATE TABLE IF NOT EXISTS nota (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    cliente_id  INTEGER NOT NULL,
                    texto       TEXT NOT NULL,
                    criado_em   TEXT NOT NULL
                )
                """;
        try (Connection c = SqliteUtil.abrirConexao(url); Statement s = c.createStatement()) {
            s.execute(sql);
        } catch (SQLException e) {
            throw new PersistenciaException("não foi possível inicializar a tabela de notas", e);
        }
    }

    @Override
    public Nota salvar(Nota nota) {
        String sql = "INSERT INTO nota (cliente_id, texto, criado_em) VALUES (?, ?, ?)";
        try (Connection c = SqliteUtil.abrirConexao(url);
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, nota.getClienteId());
            ps.setString(2, nota.getTexto());
            ps.setString(3, nota.getCriadoEm().toString());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    return new Nota(chaves.getLong(1), nota.getClienteId(), nota.getTexto(), nota.getCriadoEm());
                }
            }
            throw new PersistenciaException("não foi possível obter o id da nota", null);
        } catch (SQLException e) {
            throw new PersistenciaException("erro ao salvar nota", e);
        }
    }

    @Override
    public List<Nota> listarPorCliente(Long clienteId) {
        String sql = "SELECT * FROM nota WHERE cliente_id = ? ORDER BY id";
        List<Nota> resultado = new ArrayList<>();
        try (Connection c = SqliteUtil.abrirConexao(url);
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, clienteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultado.add(new Nota(
                            rs.getLong("id"),
                            rs.getLong("cliente_id"),
                            rs.getString("texto"),
                            LocalDateTime.parse(rs.getString("criado_em"))
                    ));
                }
            }
            return resultado;
        } catch (SQLException e) {
            throw new PersistenciaException("erro ao listar notas", e);
        }
    }
}
