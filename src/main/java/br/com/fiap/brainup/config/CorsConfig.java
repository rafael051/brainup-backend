package br.com.fiap.brainup.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * CORS Config
 * - Libera acesso do front (DEV) à API.
 * - Em PROD: prefira origens explícitas.
 */
@Configuration
public class CorsConfig {

    /**
     * WebMvcConfigurer com regras globais de CORS.
     */
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {

            /**
             * Regras de CORS:
             * - Origens DEV conhecidas
             * - Métodos e headers liberados
             * - Credenciais permitidas
             * - Cache do preflight
             *
             * ⚠ PROD: evite curingas/patterns, liste domínios oficiais.
             */
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        // DEV: fronts locais
                        .allowedOrigins(
                                "http://localhost:5173", // Vite
                                "http://localhost:3000"  // React/Next
                        )
                        // DEV: padrões (não recomendado em PROD)
                        .allowedOriginPatterns("*")
                        // Métodos permitidos
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
                        // Headers aceitos
                        .allowedHeaders("*")
                        // Headers expostos
                        .exposedHeaders("Content-Type")
                        // Cookies/Authorization
                        .allowCredentials(true)
                        // Cache do preflight (segundos)
                        .maxAge(3600);
            }
        };
    }
}
