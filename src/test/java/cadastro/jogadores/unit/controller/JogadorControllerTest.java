package cadastro.jogadores.unit.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import cadastro.jogadores.jogador.controller.JogadorController;
import cadastro.jogadores.jogador.dto.response.JogadorRespostaDTO;
import cadastro.jogadores.auth.dto.common.PageResponseDTO;
import cadastro.jogadores.common.exception.NoAvailableCodinomeException;
import cadastro.jogadores.common.exception.NotFoundException;
import cadastro.jogadores.jogador.model.jogador.Grupo;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import cadastro.jogadores.jogador.service.JogadorService;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@ExtendWith(MockitoExtension.class)
class JogadorControllerTest {

    @Mock
    private JogadorService service;


    @InjectMocks
    private JogadorController jogadorController;
    private ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    MockMvc mockMvc;

    private JogadorRespostaDTO responseDto;


    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(jogadorController).build();
        responseDto = new JogadorRespostaDTO(1L, "Brendo", "Batman", "61999999999",
                "teste@email.com", Grupo.VINGADORES, Instant.now(), Instant.now());
    }

    @Test
    @DisplayName("cadastar_dadosValidos_retornaCreated")
    void cadastar_dadosValidos_retornaCreated() throws Exception {

        when(service.CadastrarJogador(any())).thenReturn(responseDto);

        String json = """
                {
                    "nome":"Brendo",
                    "telefone":"61999999999",
                    "email":"teste@email.com",
                    "grupo":"VINGADORES"
                }
                """;

        mockMvc.perform(post("/jogador")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Cadastro Bem Sucedido"))
                .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    @DisplayName("cadastar_bodyInvalido_retornaBadRequest")
    void cadastar_bodyInvalido_retornaBadRequest() throws Exception {

        String json = """
                {
                    "nome":"",
                    "email":"abc"
                }
                """;

        mockMvc.perform(post("/jogador")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("cadastar_semCodinomesDisponiveis_retornaNotFound")
    void cadastar_semCodinomesDisponiveis_retornaNotFound() throws Exception {

        when(service.CadastrarJogador(any()))
                .thenThrow(new NoAvailableCodinomeException("sem codinomes"));

        String json = """
                {
                    "nome":"Brendo",
                    "telefone":"61999999999",
                    "email":"teste@email.com",
                    "grupo":"VINGADORES"
                }
                """;

        assertThrows(ServletException.class, () -> {

            mockMvc.perform(post("/jogador")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isNotFound());

        });
    }

    @Test
    @DisplayName("listaPaginada_parametrosValidos_retornaOk")
    void listaPaginada_parametrosValidos_retornaOk() throws Exception {

        PageResponseDTO<JogadorRespostaDTO> page =
                new PageResponseDTO<>(
                        List.of(responseDto),
                        0,
                        10,
                        1L,
                        1,
                        true
                );

        when(service.ListagemPaginado(0,10))
                .thenReturn(page);

        mockMvc.perform(get("/jogador?page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("listaPaginada_parametrosInvalidos_retornaBadRequest")
    void listaPaginada_parametrosInvalidos_retornaBadRequest() throws Exception {

        mockMvc.perform(get("/jogador?page=abc&size=10"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("BuscaporId_idExistente_retornaOk")
    void BuscaporId_idExistente_retornaOk() throws Exception {

        when(service.findById(1L))
                .thenReturn(responseDto);

        mockMvc.perform(get("/jogador/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    @DisplayName("BuscaporId_idNaoEncontrado_retornaNotFound")
    void BuscaporId_idNaoEncontrado_retornaNotFound() throws Exception {

        when(service.findById(99L))
                .thenThrow(new NotFoundException("não encontrado"));

        assertThrows(ServletException.class, () -> {

            mockMvc.perform(get("/jogador/99"))
                    .andExpect(status().isNotFound());

        });
    }

    @Test
    @DisplayName("atualizarJogador_dadosValidos_retornaOk")
    void atualizarJogador_dadosValidos_retornaOk() throws Exception {

        when(service.AtualizarJogador(eq(1L), any(), eq(false)))
                .thenReturn(responseDto);

        String json = """
                {
                    "nome":"Novo Nome",
                    "telefone":"61888888888",
                    "email":"novo@email.com",
                    "grupo":"LIGA_DA_JUSTICA"
                }
                """;

        mockMvc.perform(put("/jogador/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Jogador atualizado com sucesso"));
    }

    @Test
    @DisplayName("atualizarJogador_grupoListaTrue_retornaOk")
    void atualizarJogador_grupoListaTrue_retornaOk() throws Exception {

        when(service.AtualizarJogador(eq(1L), any(), eq(true)))
                .thenReturn(responseDto);

        String json = """
                {
                    "grupo":"LIGA_DA_JUSTICA"
                }
                """;

        mockMvc.perform(put("/jogador/1?grupoLista=true")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("atualizarJogador_jogadorNaoEncontrado_retornaNotFound")
    void atualizarJogador_jogadorNaoEncontrado_retornaNotFound() throws Exception {

        when(service.AtualizarJogador(eq(99L), any(), anyBoolean()))
                .thenThrow(new NotFoundException("não encontrado"));

        String json = """
                {
                    "nome":"Brendo",
                    "telefone":"61999999999",
                    "email":"teste@email.com",
                    "grupo":"VINGADORES"
                }
                """;

        assertThrows(ServletException.class, () -> {

            mockMvc.perform(put("/jogador/99")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isNotFound());

        });
    }

    @Test
    @DisplayName("RemoverJogadorPorId_idValido_retornaNoContent")
    void RemoverJogadorPorId_idValido_retornaNoContent() throws Exception {

        doNothing().when(service).remover(1L);

        mockMvc.perform(delete("/jogador/remover/1"))
                .andExpect(status().isNoContent())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("RemoverJogadorPorId_jogadorNaoEncontrado_retornaNotFound")
    void RemoverJogadorPorId_jogadorNaoEncontrado_retornaNotFound() throws Exception {

        doThrow(new NotFoundException("não encontrado"))
                .when(service)
                .remover(99L);

        assertThrows(ServletException.class, () -> {

            mockMvc.perform(delete("/jogador/remover/99"))
                    .andExpect(status().isNotFound());

        });
    }


    /*

    @Test
    void cadastar_dadosValidos_retorna201() throws Exception {
        JogadorRequisicaoDTO dto = new JogadorRequisicaoDTO("jogador","jog@email.com","123456",Grupo.VINGADORES);
        JogadorRespostaDTO resposta = mock(JogadorRespostaDTO.class);

        when(service.CadastrarJogador(any())).thenReturn(resposta);

        mockMvc.perform(post("/jogador")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());
    }

    @Test
    void cadastar_dadosInvalidos_retorna400() throws Exception {
        mockMvc.perform(post("/jogador")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}")) // DTO inválido (validação)
                .andExpect(status().isBadRequest());
    }

    @Test
    void listar_parametrosPadrao_retorna200() throws Exception {
        PageResponseDTO<JogadorRespostaDTO> page = mock(PageResponseDTO.class);

        when(service.ListagemPaginado(0, 10)).thenReturn(page);

        mockMvc.perform(get("/jogador"))
                .andExpect(status().isOk());
    }

    @Test
    void BuscaporId_idInexistente_retorna404() throws Exception {
        when(service.findById(99L))
                .thenThrow(new NotFoundException("Jogador nao encontrado"));


        assertThrows(ServletException.class, () -> {
            mockMvc.perform(get("/jogador/{id}", 99L))
                    .andExpect(status().isNotFound());

        });

    }


    @Test
    void atualizarJogador_dadosValidosSemTrocaGrupo_retorna200() throws Exception {
        JogadorAtualizacaoDTO dto = new JogadorAtualizacaoDTO("jogador","jog@email.com","123456",Grupo.VINGADORES);
        JogadorRespostaDTO resposta = mock(JogadorRespostaDTO.class);

        when(service.AtualizarJogador(eq(1L), any(), eq(false)))
                .thenReturn(resposta);

        mockMvc.perform(put("/jogador/{id}", 1L)
                        .param("grupoLista", "false")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());
    }

    @Test
    void atualizarJogador_semCodinomeDisponivel_retorna400() throws Exception {
        JogadorAtualizacaoDTO dto = new JogadorAtualizacaoDTO("jogador","jog@email.com","123456",Grupo.VINGADORES);

        when(service.AtualizarJogador(eq(1L), any(), eq(true)))
                .thenThrow(new NoAvailableCodinomeException("Sem codinomes"));

        assertThrows(ServletException.class, () -> {
            mockMvc.perform(put("/jogador/{id}", 1L)
                            .param("grupoLista", "true")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(dto)))
                    .andExpect(status().isBadRequest());

        });

    }

    @Test
    void RemoverJogadorPorId_idExistente_retorna204() throws Exception {
        mockMvc.perform(delete("/jogador/{id}", 1L))
                .andExpect(status().isNoContent());
    }

    @Test
    void RemoverJogadorPorId_idInexistente_retorna404() throws Exception {
        doThrow(new NotFoundException("Jogador nao encontrado"))
                .when(service).remover(99L);

        assertThrows(AssertionError.class, () -> {
            mockMvc.perform(delete("/jogador/{id}", 99L))
                    .andExpect(status().isNotFound());

        });



    }



     */




}