package com.dio.cliente.infraestrutura.configuracao;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Libera CORS para que o SPA (frontend estático no Netlify) consiga consumir
 * a API REST a partir de outro domínio.
 *
 * <p>Para estudo está liberado para qualquer origem ({@code *}). Em produção,
 * restrinja {@code allowedOriginPatterns} para a(s) origem(ns) do seu frontend.
 */
@Configuration
public class ConfiguracaoCors implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*");
    }
}
