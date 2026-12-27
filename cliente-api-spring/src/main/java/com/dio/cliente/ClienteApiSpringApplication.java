package com.dio.cliente;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de entrada da API Spring.
 *
 * <p>Compare com {@code AplicacaoCli} do projeto puro: aqui não há "Composition
 * Root" manual — o {@code @SpringBootApplication} escaneia os componentes
 * ({@code @Service}, {@code @RestController}, {@code @Component}) e monta o
 * container de injeção automaticamente.
 */
@SpringBootApplication
public class ClienteApiSpringApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClienteApiSpringApplication.class, args);
    }
}
