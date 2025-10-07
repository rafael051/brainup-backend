package br.com.fiap.brainup.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.UUID;

/**
 * Alternative
 * - Representa uma alternativa de questão.
 * - Usada em quizzes para compor o conjunto de opções.
 *
 * Anotações Lombok:
 * - @Data: getters/setters/toString/equals/hashCode
 * - @NoArgsConstructor: construtor vazio
 * - @AllArgsConstructor: construtor com todos os campos
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Alternative {

    /** Identificador único da alternativa (UUID). */
    private UUID id;

    /** Texto exibido para o usuário (ex.: "Opção A"). */
    private String text;

    /** Indica se esta alternativa é a correta. */
    private boolean correct;
}
