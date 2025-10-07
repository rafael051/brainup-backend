package br.com.fiap.brainup.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Question
 * - Representa uma pergunta do quiz com suas alternativas.
 *
 * Anotações Lombok:
 * - @Data: getters/setters/toString/equals/hashCode
 * - @NoArgsConstructor: construtor padrão sem parâmetros
 * - @AllArgsConstructor: construtor com todos os campos
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Question {

    /** Identificador único da pergunta (UUID). */
    private UUID id;

    /** Enunciado da pergunta. */
    private String text;

    /** Lista de alternativas associadas à pergunta. */
    private List<Alternative> alternatives = new ArrayList<>();
}
