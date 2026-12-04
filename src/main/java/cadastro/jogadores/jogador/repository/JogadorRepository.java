package cadastro.jogadores.jogador.repository;


import cadastro.jogadores.jogador.model.jogador.Jogador;
import cadastro.jogadores.jogador.model.jogador.Grupo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JogadorRepository extends JpaRepository<Jogador, Long> {

    Optional<Jogador> findByCodinomeAndGrupo(String codinome, Grupo grupo);

}
