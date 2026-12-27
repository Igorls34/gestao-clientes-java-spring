package com.dio.cliente.infraestrutura.persistencia;

import com.dio.cliente.dominio.Cliente;
import com.dio.cliente.dominio.ConstrutorCliente;
import com.dio.cliente.dominio.Nota;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Teste de integração da implementação JDBC (SQLite) usando um arquivo temporário.
 */
class RepositorioClienteJdbcTest {

    @TempDir
    Path tempDir;

    private String url() {
        return "jdbc:sqlite:" + tempDir.resolve("teste.db").toAbsolutePath();
    }

    @Test
    void salvaEBuscaPorId() {
        RepositorioCliente repo = new RepositorioClienteJdbc(url());
        Cliente cliente = new ConstrutorCliente()
                .nome("Maria Silva")
                .documento("11144477735")
                .email("maria@exemplo.com")
                .construir();

        repo.salvar(cliente);

        assertNotNull(cliente.getId());
        Cliente buscado = repo.buscarPorId(cliente.getId()).orElseThrow();
        assertEquals("Maria Silva", buscado.getNome());
        assertEquals("11144477735", buscado.getDocumento());
    }

    @Test
    void atualizaRegistroExistente() {
        RepositorioCliente repo = new RepositorioClienteJdbc(url());
        Cliente cliente = new ConstrutorCliente().nome("Maria").documento("11144477735").construir();
        repo.salvar(cliente);

        cliente.atualizarDados("Maria S. Silva", "11144477735", null, "m@x.com", "SITE");
        repo.salvar(cliente);

        Cliente atualizado = repo.buscarPorId(cliente.getId()).orElseThrow();
        assertEquals("Maria S. Silva", atualizado.getNome());
        assertEquals("m@x.com", atualizado.getEmail());
    }

    @Test
    void buscaPorDocumento() {
        RepositorioCliente repo = new RepositorioClienteJdbc(url());
        repo.salvar(new ConstrutorCliente().nome("Empresa").documento("11222333000181").construir());

        assertTrue(repo.buscarPorDocumento("11222333000181").isPresent());
    }

    @Test
    void salvaEListaNotasPorCliente() {
        RepositorioNota repo = new RepositorioNotaJdbc(url());

        Nota nota1 = repo.salvar(Nota.nova(1L, "Ligar segunda"));
        Nota nota2 = repo.salvar(Nota.nova(1L, "Enviar proposta"));

        assertNotNull(nota1.getId());
        assertEquals(2, repo.listarPorCliente(1L).size());
    }
}
