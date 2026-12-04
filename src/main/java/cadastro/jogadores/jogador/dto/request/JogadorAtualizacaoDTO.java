package cadastro.jogadores.jogador.dto.request;

import cadastro.jogadores.jogador.model.jogador.Grupo;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

public record JogadorAtualizacaoDTO( String nome, @Email String Email, String telefone,
                                     @NotNull Grupo grupo) {
}
