package cadastro.jogadores.jogador.mapper;

import cadastro.jogadores.jogador.dto.request.JogadorRequisicaoDTO;
import cadastro.jogadores.jogador.dto.response.JogadorRespostaDTO;
import cadastro.jogadores.jogador.model.jogador.Jogador;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface JogadorMapper {


    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "restoredBy", ignore = true)
    @Mapping(target = "restoredAt", ignore = true)
    @Mapping(target = "deletedBy", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "codinome", ignore = true)
    @Mapping(target = "id", ignore = true)
    Jogador paraEntidade (JogadorRequisicaoDTO dto);

    JogadorRespostaDTO paraRespostaDTO(Jogador jogador);

    List<JogadorRespostaDTO> paraListaRespostaDTO (List<Jogador> list);
}
