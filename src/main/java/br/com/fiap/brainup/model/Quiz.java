package br.com.fiap.brainup.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Quiz
 * - Agrega perguntas (Question) e jogadores (Player).
 *
 * Anotações Lombok:
 * - @Data: getters/setters/toString/equals/hashCode
 * - @NoArgsConstructor: construtor padrão
 * - @AllArgsConstructor: construtor com todos os campos
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Quiz {

    /** Identificador único do quiz (UUID). */
    private UUID id;

    /** Conjunto de perguntas do quiz. */
    private List<Question> questions = new ArrayList<>();

    /** Lista de jogadores participantes. */
    private List<Player> players = new ArrayList<>();

    /**
     * Adiciona um jogador ao quiz.
     * @param player jogador a ser incluído
     */
    public void addPlayer(Player player) {
        this.players.add(player);
    }
}
