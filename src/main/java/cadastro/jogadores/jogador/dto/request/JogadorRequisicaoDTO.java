package cadastro.jogadores.jogador.dto.request;

import cadastro.jogadores.jogador.model.jogador.Grupo;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record JogadorRequisicaoDTO(@NotBlank String nome, @Email String email,@NotBlank String telefone,
                                   @NotNull Grupo grupo) {
}
