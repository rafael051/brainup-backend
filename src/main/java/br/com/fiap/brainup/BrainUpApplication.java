package br.com.fiap.brainup;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * BrainUpApplication
 * - Ponto de entrada da aplicação Spring Boot.
 * - Faz o bootstrap do contexto e inicia o servidor embutido.
 */
@SpringBootApplication
public class BrainUpApplication {

    public static void main(String[] args) {
        // Inicia a aplicação (Spring Boot + Tomcat/Jetty embutido)
        SpringApplication.run(BrainUpApplication.class, args);
    }
}
