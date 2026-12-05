package cadastro.jogadores.unit.service;

import cadastro.jogadores.common.config.restTemplate.CodinomeClienteExterno;
import cadastro.jogadores.jogador.dto.request.JogadorAtualizacaoDTO;
import cadastro.jogadores.jogador.dto.request.JogadorRequisicaoDTO;
import cadastro.jogadores.jogador.dto.response.JogadorRespostaDTO;
import cadastro.jogadores.auth.dto.common.PageResponseDTO;
import cadastro.jogadores.common.exception.NoAvailableCodinomeException;
import cadastro.jogadores.common.exception.NotFoundException;
import cadastro.jogadores.common.loggin.logger.BusinessEventLogger;
import cadastro.jogadores.common.loggin.logger.ErrorLogger;
import cadastro.jogadores.common.loggin.logger.PerformanceLogger;
import cadastro.jogadores.jogador.mapper.JogadorMapper;
import cadastro.jogadores.jogador.model.jogador.Grupo;
import cadastro.jogadores.jogador.model.jogador.Jogador;
import cadastro.jogadores.jogador.observability.JogadorMetrics;
import cadastro.jogadores.jogador.repository.JogadorRepository;
import cadastro.jogadores.jogador.service.JogadorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;


import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class JogadorServiceTest {

    @Mock
    private JogadorRepository repository;

    @Mock
    private CodinomeClienteExterno client;

    @Mock
    private JogadorMapper jogadorMapper;

    @Mock
    private BusinessEventLogger businessEventLogger;

    @Mock
    private PerformanceLogger performanceLogger;

    @Mock
    private ErrorLogger errorLogger;

    @Mock
    private JogadorMetrics metrics;


    @InjectMocks
    private JogadorService service;

    private Jogador jogador;
    private JogadorRespostaDTO respostaDTO;
    private JogadorRequisicaoDTO requisicaoDTO;
    private JogadorAtualizacaoDTO atualizacaoDTO;


    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        requisicaoDTO = mock(JogadorRequisicaoDTO.class);

        jogador = new Jogador(1L,"Brendo","teste@email.com",
                "61999999999","Thor",Grupo.VINGADORES);
        respostaDTO = new JogadorRespostaDTO(1L, "Brendo", "teste@email.com", "61999999999",
                "Thor", Grupo.VINGADORES, Instant.now(), Instant.now());

        requisicaoDTO = new JogadorRequisicaoDTO("Brendo", "teste@email.com",
                "61999999999", Grupo.VINGADORES);

        atualizacaoDTO = new JogadorAtualizacaoDTO("Novo Nome", "novo@email.com",
                "61888888888", Grupo.LIGA_DA_JUSTICA);

    }


    @Test
    @DisplayName("CadastrarJogador_codinomeDisponivel_retornaJogadorCriado")
    void CadastrarJogador_codinomeDisponivel_retornaJogadorCriado() {

        when(client.BuscaPorGrupo("VINGADORES")).thenReturn(List.of("Thor","Hulk"));
        when(repository.findByCodinomeAndGrupo(anyString(), eq(Grupo.VINGADORES))).thenReturn(Optional.empty());
        when(jogadorMapper.paraEntidade(requisicaoDTO)).thenReturn(jogador);
        when(repository.save(any())).thenReturn(jogador);
        when(jogadorMapper.paraRespostaDTO(jogador)).thenReturn(respostaDTO);

        when(metrics.medircriacao(any()))
                .thenAnswer(invocation -> {
                    Supplier<Jogador> operacao = invocation.getArgument(0);
                    return operacao.get();
                });


        JogadorRespostaDTO resposta = service.CadastrarJogador(requisicaoDTO);

        assertNotNull(resposta);
        assertEquals("Thor", resposta.codinome());

        verify(repository).save(any());
        verify(businessEventLogger).logEvent(any(),any(),any(),any());
    }


    @Test
    @DisplayName("CadastrarJogador_semCodinomeDisponivel_lancaNoAvailableCodinomeException")
    void CadastrarJogador_semCodinomeDisponivel_lancaNoAvailableCodinomeException() {

        when(client.BuscaPorGrupo("VINGADORES")).thenReturn(List.of("Thor","Hulk"));
        when(repository.findByCodinomeAndGrupo(anyString(), eq(Grupo.VINGADORES))).thenReturn(Optional.of(jogador));

        assertThrows(NoAvailableCodinomeException.class,
                () -> service.CadastrarJogador(requisicaoDTO)
        );

        verify(repository, never()).save(any());
    }


    @Test
    @DisplayName("ListagemPaginado_parametrosValidos_retornaPagina")
    void ListagemPaginado_parametrosValidos_retornaPagina() {

        Page<Jogador> page = new PageImpl<>(List.of(jogador));

        when(repository.findAll(any(Pageable.class))).thenReturn(page);
        when(jogadorMapper.paraRespostaDTO(jogador)).thenReturn(respostaDTO);

        PageResponseDTO<JogadorRespostaDTO> resposta = service.ListagemPaginado(0,10);

        assertEquals(1,resposta.content().size());
    }

    @Test
    @DisplayName("findById_idExistente_retornaJogador")
    void findById_idExistente_retornaJogador() {

        when(repository.findById(1L)).thenReturn(Optional.of(jogador));
        when(jogadorMapper.paraRespostaDTO(jogador)).thenReturn(respostaDTO);

        JogadorRespostaDTO resposta = service.findById(1L);

        assertEquals(1L,resposta.id());
    }

    @Test
    @DisplayName("findById_idInexistente_lancaNotFoundException")
    void findById_idInexistente_lancaNotFoundException() {

        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                NotFoundException.class,
                () -> service.findById(99L)
        );
    }

    @Test
    @DisplayName("AtualizarJogador_semAlteracaoGrupo_retornaJogadorAtualizado")
    void AtualizarJogador_semAlteracaoGrupo_retornaJogadorAtualizado() {

        when(repository.findById(1L)).thenReturn(Optional.of(jogador));
        when(repository.save(any())).thenReturn(jogador);
        when(jogadorMapper.paraRespostaDTO(jogador)).thenReturn(respostaDTO);

        JogadorRespostaDTO resposta = service.AtualizarJogador(1L, atualizacaoDTO,false);

        assertNotNull(resposta);

        verify(client, never()).BuscaPorGrupo(any());
    }

    @Test
    @DisplayName("AtualizarJogador_alteracaoGrupoComCodinomeDisponivel_retornaJogadorAtualizado")
    void AtualizarJogador_alteracaoGrupoComCodinomeDisponivel_retornaJogadorAtualizado() {

        when(repository.findById(1L)).thenReturn(Optional.of(jogador));
        when(client.BuscaPorGrupo("LIGA_DA_JUSTICA")).thenReturn(List.of("Batman"));
        when(repository.findByCodinomeAndGrupo(anyString(), eq(Grupo.LIGA_DA_JUSTICA))).thenReturn(Optional.empty());
        when(repository.save(any())).thenReturn(jogador);
        when(jogadorMapper.paraRespostaDTO(jogador)).thenReturn(respostaDTO);

        JogadorRespostaDTO resposta = service.AtualizarJogador(1L, atualizacaoDTO,true);

        assertNotNull(resposta);
        verify(client).BuscaPorGrupo("LIGA_DA_JUSTICA");
    }

    @Test
    @DisplayName("AtualizarJogador_alteracaoGrupoSemCodinomeDisponivel_lancaNoAvailableCodinomeException")
    void AtualizarJogador_alteracaoGrupoSemCodinomeDisponivel_lancaNoAvailableCodinomeException() {

        when(repository.findById(1L)).thenReturn(Optional.of(jogador));
        when(client.BuscaPorGrupo("LIGA_DA_JUSTICA")).thenReturn(List.of("Batman"));
        when(repository.findByCodinomeAndGrupo(anyString(), eq(Grupo.LIGA_DA_JUSTICA))).thenReturn(Optional.of(jogador));

        assertThrows(
                NoAvailableCodinomeException.class,
                () -> service.AtualizarJogador(1L, atualizacaoDTO,true)
        );

        verify(repository, never()).save(any());
    }

}