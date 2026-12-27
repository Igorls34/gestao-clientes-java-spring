package com.dio.cliente.interfaces.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Endpoints de observabilidade e identidade do serviço.
 *
 * <p>Convenção do ecossistema: todo serviço expõe {@code /health} (sinal de vida)
 * e {@code /info} (identidade/versão). Nenhuma regra de negócio aqui — apenas
 * metadados para operação/deploy.
 */
@RestController
public class ControladorSistema {

    /** Sinal de vida: responde 200 quando o processo está de pé. */
    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }

    /** Identidade e versão do app (fonte de verdade para operação). */
    @GetMapping("/info")
    public Map<String, String> info() {
        return Map.of(
                "app", "cliente-api-spring",
                "versao", "1.0.0",
                "descricao", "CRUD de clientes com Spring Web + Data JPA + Thymeleaf"
        );
    }
}
