package com.dio.cliente.infraestrutura.persistencia;

import com.dio.cliente.dominio.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositório Spring Data JPA.
 *
 * <p><b>Contraste com o projeto puro:</b> lá havia uma interface manual
 * ({@code RepositorioCliente}) + implementações em memória e JDBC (SQL na mão).
 * Aqui o Spring Data gera a implementação automaticamente a partir dos nomes dos
 * métodos (derived queries) — {@code findByDocumento} vira um {@code SELECT} por
 * documento sem uma linha de SQL.
 */
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByDocumento(String documento);
}
