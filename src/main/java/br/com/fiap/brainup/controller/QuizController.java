package br.com.fiap.brainup.controller;

import br.com.fiap.brainup.model.Player;
import br.com.fiap.brainup.repository.QuizRepository;
import br.com.fiap.brainup.service.SseHub;
import br.com.fiap.brainup.dto.request.ExitRequest;
import br.com.fiap.brainup.dto.request.StartRequest;
import br.com.fiap.brainup.dto.response.StartResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * QuizController
 * - Endpoints: /start, /exit, /stream/admin (SSE)
 * - Regras: nome saneado; notifica admins em join/exit; fecha SSE do player em exit.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping(produces = MediaType.APPLICATION_JSON_VALUE)
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class QuizController {

    private final QuizRepository repo;
    private final SseHub sse;

    // SSE admin: painel recebe eventos (player.joined/exited)
    @GetMapping(path = "/stream/admin", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamAdmin() {
        return sse.registerAdminStream();
    }

    // Inicia jogador: cria Player, registra emitter, avisa admins, retorna ID
    @PostMapping(path = "/start", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<StartResponse> start(@RequestBody StartRequest req) {
        String name = Optional.ofNullable(req.getPlayerName())
                .map(String::trim).filter(s -> !s.isEmpty())
                .orElse("Guest");

        Player p = repo.addPlayer(name);

        SseEmitter playerEmitter = new SseEmitter(0L); // sem timeout
        sse.storePlayerEmitter(p.getId(), playerEmitter);

        sse.broadcastToAdmins("player.joined", Map.of(
                "id", p.getId(),
                "name", p.getName(),
                "score", p.getScore(),
                "active", p.getActive()
        ));

        return ResponseEntity.status(HttpStatus.CREATED).body(new StartResponse(p.getId()));
    }

    // Saída do jogador: valida ID, marca inativo, fecha SSE (se existir), avisa admins
    @PostMapping(path = "/exit", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> exit(@RequestBody ExitRequest req) {
        UUID id = req.getPlayerId();
        if (id == null) {
            return ResponseEntity.badRequest().body(Map.of("ok", false, "error", "playerId é obrigatório"));
        }

        repo.markInactive(id);

        repo.findPlayer(id).ifPresent(p -> {
            sse.closePlayer(p.getId());
            sse.broadcastToAdmins("player.exited", Map.of(
                    "id", p.getId(),
                    "name", p.getName(),
                    "score", p.getScore(),
                    "active", p.getActive()
            ));
        });

        return ResponseEntity.ok(Map.of("ok", true));
    }

}
