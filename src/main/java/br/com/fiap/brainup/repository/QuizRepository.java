package br.com.fiap.brainup.repository;

import br.com.fiap.brainup.model.Alternative;
import br.com.fiap.brainup.model.Player;
import br.com.fiap.brainup.model.Question;
import br.com.fiap.brainup.model.Quiz;
import org.springframework.stereotype.Repository;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * QuizRepository
 * - Armazena o estado do quiz em memória (thread-safe).
 * - Mantém listas de perguntas, jogadores e emissores SSE.
 */
@Repository
public class QuizRepository {

    /** Instância única do Quiz (listas thread-safe). */
    private final Quiz quiz =
            new Quiz(UUID.randomUUID(), new CopyOnWriteArrayList<>(), new CopyOnWriteArrayList<>());

    /** SSE para admin (múltiplos painéis podem se conectar). */
    private final List<SseEmitter> adminEmitters = new CopyOnWriteArrayList<>();

    /** SSE por jogador (id -> emitter). */
    private final Map<UUID, SseEmitter> playerEmitters = new ConcurrentHashMap<>();

    /** Construtor sem seed — popular via DataLoader/fixtures se necessário. */
    public QuizRepository() { /* seed opcional movido para classe dedicada */ }

    // ===================== Quiz =====================

    /** Retorna a instância atual do quiz. */
    public Quiz getQuiz() { return quiz; }

    // ===================== Players =====================

    /** Adiciona jogador saneando nome e aplicando defaults no construtor de Player. */
    public Player addPlayer(String name) {
        String sanitized = Optional.ofNullable(name).map(String::trim).filter(s -> !s.isEmpty()).orElse("Guest");
        Player p = new Player(sanitized);     // construtor já define id, score=0, active=true
        quiz.addPlayer(p);
        return p;
    }

    /** Busca jogador por ID. */
    public Optional<Player> findPlayer(UUID id) {
        return quiz.getPlayers().stream().filter(p -> Objects.equals(p.getId(), id)).findFirst();
    }

    /** Marca jogador como inativo (idempotente). */
    public void markInactive(UUID id) { findPlayer(id).ifPresent(p -> p.setActive(false)); }

    // ===================== SSE Holders =====================

    /** Lista de emissores do admin. */
    public List<SseEmitter> getAdminEmitters() { return adminEmitters; }

    /** Mapa de emissores por jogador. */
    public Map<UUID, SseEmitter> getPlayerEmitters() { return playerEmitters; }

    /** Adiciona/Remove emissor de admin. */
    public void addAdminEmitter(SseEmitter em) { adminEmitters.add(em); }
    public void removeAdminEmitter(SseEmitter em) { adminEmitters.remove(em); }

    /** Adiciona/Remove emissor de player. */
    public void putPlayerEmitter(UUID id, SseEmitter em) { playerEmitters.put(id, em); }
    public SseEmitter removePlayerEmitter(UUID id) { return playerEmitters.remove(id); }
}
