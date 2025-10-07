package br.com.fiap.brainup.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;

/**
 * DTO: StartResponse
 * - Retorno do endpoint POST /start.
 * - Contém o identificador único do jogador criado.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StartResponse {

    /** Identificador único do jogador criado. */
    private UUID playerId;
}
