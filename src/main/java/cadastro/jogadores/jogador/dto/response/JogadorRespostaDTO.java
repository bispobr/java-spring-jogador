package cadastro.jogadores.jogador.dto.response;

import cadastro.jogadores.jogador.model.jogador.Grupo;

import java.time.Instant;

public record JogadorRespostaDTO(Long id, String nome, String email, String telefone,
                                 String codinome, Grupo grupo, Instant createdAt, Instant updatedAt) {
}
