package br.com.fiap.brainup.service;

import br.com.fiap.brainup.repository.QuizRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * SseHub
 * - Centraliza o gerenciamento de SSE para admin e players.
 * - Mantém registro/limpeza de emissores e envio seguro de eventos.
 */
@Service
@RequiredArgsConstructor
public class SseHub {

    /** Sem timeout (conexão mantida pelo browser). */
    private static final long NO_TIMEOUT = 0L;
    /** Tempo de reconexão sugerido ao cliente (ms). */
    private static final long RETRY_MS   = 15_000L;

    private final QuizRepository repo;

    // ======================== ADMIN STREAM ========================

    /**
     * Registra o stream do painel admin.
     * - Adiciona emitter ao repositório e define callbacks de limpeza.
     * - Envia evento inicial "ready".
     */
    public SseEmitter registerAdminStream() {
        SseEmitter emitter = new SseEmitter(NO_TIMEOUT);
        repo.addAdminEmitter(emitter);

        // Callbacks: removem o emitter em qualquer finalização
        emitter.onCompletion(() -> repo.removeAdminEmitter(emitter));
        emitter.onTimeout(()   -> repo.removeAdminEmitter(emitter));
        emitter.onError(e      -> repo.removeAdminEmitter(emitter));

        // Evento inicial
        try {
            emitter.send(SseEmitter.event()
                    .id(UUID.randomUUID().toString())
                    .name("ready")
                    .reconnectTime(RETRY_MS)
                    .data("admin-stream-ready"));
        } catch (Throwable ignored) {
            // Se falhar, os callbacks acima já cuidam da limpeza.
        }
        return emitter;
    }

    /** Envia um evento para todos os administradores conectados. */
    public void broadcastToAdmins(String eventName, Object data) {
        for (SseEmitter em : List.copyOf(repo.getAdminEmitters())) {
            safeSend(em, eventName, data);
        }
    }

    /** Envia um ping periódico (mantém conexões vivas). */
    public void pingAdmins() {
        broadcastToAdmins("ping", Map.of("ts", System.currentTimeMillis()));
    }

    /** Encerra todas as conexões de administradores. */
    public void closeAllAdmins() {
        for (SseEmitter em : List.copyOf(repo.getAdminEmitters())) {
            try { em.complete(); } catch (Throwable ignored) {}
        }
        repo.getAdminEmitters().clear();
    }

    // ======================== PLAYER STREAM ========================

    /**
     * Associa um emitter a um jogador.
     * - Registra callbacks de limpeza.
     * - Emite "player.ready" ao conectar.
     */
    public void storePlayerEmitter(UUID playerId, SseEmitter emitter) {
        repo.putPlayerEmitter(playerId, emitter);

        emitter.onCompletion(() -> repo.removePlayerEmitter(playerId));
        emitter.onTimeout(()   -> repo.removePlayerEmitter(playerId));
        emitter.onError(e      -> repo.removePlayerEmitter(playerId));

        safeSend(emitter, "player.ready", Map.of("playerId", playerId));
    }

    /** Envia um evento apenas para um jogador. */
    public void sendToPlayer(UUID playerId, String eventName, Object data) {
        SseEmitter em = repo.getPlayerEmitters().get(playerId);
        if (em != null) safeSend(em, eventName, data);
    }

    /** Encerra e remove o emitter de um jogador. */
    public void closePlayer(UUID playerId) {
        SseEmitter em = repo.removePlayerEmitter(playerId);
        if (em != null) {
            try { em.complete(); } catch (Throwable ignored) {}
        }
    }

    // ======================== UTIL: ENVIO SEGURO ========================

    /**
     * Envio resiliente:
     * - Se falhar (cliente desconectou), remove o emitter das coleções.
     * - Não chama em.complete() aqui para evitar IllegalStateException.
     */
    private void safeSend(SseEmitter em, String eventName, Object data) {
        try {
            em.send(SseEmitter.event().name(eventName).data(data, MediaType.APPLICATION_JSON));
        } catch (Throwable ex) {
            repo.removeAdminEmitter(em);
            repo.getPlayerEmitters().values().removeIf(v -> v == em);
        }
    }
}
