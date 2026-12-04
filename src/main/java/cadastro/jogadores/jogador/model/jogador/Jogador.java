package cadastro.jogadores.jogador.model.jogador;

import cadastro.jogadores.common.audit.Auditoria;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "Jogadores")


public class Jogador extends Auditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false)
    private String nome;

    @Column(nullable=false, unique=false)
    private String email;

    private String telefone;

    @Column(nullable=false,unique = true)
    private String codinome;

    @Enumerated(EnumType.STRING)
    @Column(name="source_list", nullable=false)
    private Grupo grupo;

}
