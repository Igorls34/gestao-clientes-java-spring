package com.dio.cliente.infraestrutura.persistencia;

import com.dio.cliente.dominio.Nota;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotaRepository extends JpaRepository<Nota, Long> {

    List<Nota> findByClienteId(Long clienteId);
}
