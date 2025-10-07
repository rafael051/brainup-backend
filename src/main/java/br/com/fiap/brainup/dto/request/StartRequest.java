package br.com.fiap.brainup.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO: StartRequest
 * - Payload do POST /start.
 * - Contém o nome do jogador a ser criado.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StartRequest {

    /** Nome do jogador (obrigatório, até 80 caracteres). */
    @NotBlank(message = "O campo playerName é obrigatório")
    @Size(max = 80, message = "playerName deve ter no máximo 80 caracteres")
    private String playerName;
}
