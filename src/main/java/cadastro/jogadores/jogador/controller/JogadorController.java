package cadastro.jogadores.jogador.controller;

import cadastro.jogadores.jogador.dto.request.JogadorAtualizacaoDTO;
import cadastro.jogadores.jogador.dto.request.JogadorRequisicaoDTO;
import cadastro.jogadores.jogador.dto.response.JogadorRespostaDTO;
import cadastro.jogadores.common.response.PagedResponse;
import cadastro.jogadores.common.response.ResponseApi;
import cadastro.jogadores.common.response.ResponseBuilder;
import cadastro.jogadores.jogador.service.JogadorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/jogador")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Jogador", description = "Endpoints para gerenciamento de jogadores")
public class JogadorController {

    private final  JogadorService service;

    public JogadorController(JogadorService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Cadastar jogadores ", description = "Endpoint responsável por cadastar novos jogadores ")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "jogador Cadastrado com sucesso",
                    content = @Content(schema = @Schema(implementation = JogadorRespostaDTO.class))),
            @ApiResponse(responseCode = "400", description = "Erro de validação nos campos",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "401", description = "Credenciais de autenticação inválidas",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "403", description = "Requisição não autorizada",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "404", description = "Não encontrado jogadores disponiveis",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "500", description = "Erro interno",
                    content = @Content(schema = @Schema(hidden = true)))
    })
    public ResponseEntity<ResponseApi<JogadorRespostaDTO>> cadastar(@Valid @RequestBody JogadorRequisicaoDTO dto) {

        return  ResponseBuilder.created(service.CadastrarJogador(dto),"Cadastro Bem Sucedido");
    }


    @GetMapping
    @Operation(summary = "Listar jogadores", description = "Endpoint responsável por listar jogadores  com paginação")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de jogadores retornada com sucesso",
                    content = @Content(schema = @Schema(implementation = JogadorRespostaDTO.class))),
            @ApiResponse(responseCode = "401", description = "Credenciais de autenticação inválidas",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "403", description = "Requisição não autorizada",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "500", description = "Erro interno",
                    content = @Content(schema = @Schema(hidden = true)))
    })
    public  ResponseEntity<ResponseApi<PagedResponse<JogadorRespostaDTO>>> listaPaginada(@RequestParam(defaultValue = "0") int page,
                                                                                         @RequestParam(defaultValue = "10") int size) {

        return ResponseBuilder.pagedFromDTO(service.ListagemPaginado(page, size));
    }



    @GetMapping("/{id}")
    @Operation(summary = "Buscar jogador", description = "Endpoint responsável por listar jogador por id ")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de jogador retornada com sucesso",
                    content = @Content(schema = @Schema(implementation = JogadorRespostaDTO.class))),
            @ApiResponse(responseCode = "401", description = "Credenciais de autenticação inválidas",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "403", description = "Requisição não autorizada",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "404", description = "jogador não encontrado",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "500", description = "Erro interno",
                    content = @Content(schema = @Schema(hidden = true)))
    })
    public  ResponseEntity<ResponseApi<JogadorRespostaDTO>> BuscaporId(@PathVariable Long id) {

        return ResponseBuilder.ok(service.findById(id));

    }



    @PutMapping("/{id}")
    @Operation(summary = "Atualizar jogador", description = "Endpoint responsável por atualizar dados do jogador")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "jogador atualizado com sucesso",
                    content = @Content(schema = @Schema(implementation = JogadorRespostaDTO.class))),
            @ApiResponse(responseCode = "400", description = "Erro de validação nos campos",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "401", description = "Credenciais de autenticação inválidas",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "403", description = "Requisição não autorizada",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "500", description = "Erro interno",
                    content = @Content(schema = @Schema(hidden = true)))
    })
    public ResponseEntity<ResponseApi<JogadorRespostaDTO>> atualizarJogador(@PathVariable Long id, @Valid @RequestBody JogadorAtualizacaoDTO dto,
                                    @RequestParam(name="grupoLista", defaultValue = "false") boolean grupoLista) {

        return  ResponseBuilder.ok(service.AtualizarJogador(id, dto, grupoLista),"Jogador atualizado com sucesso");
    }

    @DeleteMapping("/remover/{id}")
    @Operation(summary = "Remover jogador", description = "Endpoint responsável por remover jogador ")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "jogador removido com sucesso",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "401", description = "Credenciais de autenticação inválidas",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "403", description = "Requisição não autorizada",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "404", description = "jogador não encontrado",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "500", description = "Erro interno",
                    content = @Content(schema = @Schema(hidden = true)))
    })
    public ResponseEntity<ResponseApi<Void>> RemoverJogadorPorId(@PathVariable Long id) {

        service.remover(id);
        return ResponseBuilder.noContent();

    }


}
