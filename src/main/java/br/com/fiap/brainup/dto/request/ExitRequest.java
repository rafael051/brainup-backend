package br.com.fiap.brainup.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * DTO: ExitRequest
 * - Payload do POST /exit.
 * - Contém apenas o identificador do jogador.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExitRequest {

    /** Identificador único do jogador ativo. */
    @NotNull(message = "O campo playerId é obrigatório")
    private UUID playerId;
}
