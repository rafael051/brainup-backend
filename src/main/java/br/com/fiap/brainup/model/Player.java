package br.com.fiap.brainup.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.UUID;

/**
 * Player
 * - Representa um jogador participante do quiz.
 * - Cada jogador possui ID único, nome, pontuação e status ativo.
 *
 * Anotações Lombok:
 * - @Data: gera getters/setters/toString/equals/hashCode
 * - @NoArgsConstructor: construtor padrão sem parâmetros
 * - @AllArgsConstructor: construtor com todos os campos
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Player {

    /** Identificador único do jogador (UUID). */
    private UUID id;

    /** Nome do jogador. */
    private String name;

    /** Pontuação atual do jogador. */
    private int score;

    /** Indica se o jogador está ativo no jogo. */
    private Boolean active;

    /**
     * Construtor simplificado usado ao criar novo jogador.
     * - Gera automaticamente o UUID.
     * - Inicia score com 0 e define active = true.
     */
    public Player(String name) {
        this(UUID.randomUUID(), name, 0, true);
    }
}
