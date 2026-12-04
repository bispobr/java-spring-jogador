package cadastro.jogadores.jogador.service;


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
import cadastro.jogadores.jogador.model.jogador.Jogador;
import cadastro.jogadores.jogador.observability.JogadorMetrics;
import cadastro.jogadores.jogador.repository.JogadorRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class JogadorService {


    private final JogadorRepository repository;
    private final CodinomeClienteExterno client;
    private final JogadorMapper jogadorMapper;
    private final BusinessEventLogger businessEventLogger;
    private final PerformanceLogger performanceLogger;
    private final ErrorLogger errorLogger;
    private final JogadorMetrics metrics;


    public JogadorService(JogadorRepository repository, CodinomeClienteExterno client, JogadorMapper jogadorMapper,
                          BusinessEventLogger businessEventLogger, PerformanceLogger performanceLogger, ErrorLogger errorLogger,
                          JogadorMetrics metrics) {
        this.repository = repository;
        this.client = client;
        this.jogadorMapper = jogadorMapper;
        this.businessEventLogger = businessEventLogger;
        this.performanceLogger = performanceLogger;
        this.errorLogger = errorLogger;
        this.metrics = metrics;
    }

    @Transactional
    @CachePut(value = "jogador", key = "#result.id")
    public JogadorRespostaDTO CadastrarJogador(JogadorRequisicaoDTO dto) {

        long start = System.currentTimeMillis();


        List<String> codinomes = client.BuscaPorGrupo(dto.grupo().name());


        Optional<String> escolha = codinomes.stream()
                .filter(c -> repository.findByCodinomeAndGrupo(c, dto.grupo()).isEmpty())
                .findFirst();

        if (escolha.isEmpty()) {
            errorLogger.logError("400","codinomes indisponiveis  para cadastro",null);
            throw new NoAvailableCodinomeException("A lista " + dto.grupo() + " não possui codinomes disponíveis.");
        }


        Jogador novoJogador = jogadorMapper.paraEntidade(dto);
        novoJogador.setCodinome(escolha.get());
        novoJogador.setCreatedAt(Instant.now());
        novoJogador.setUpdatedAt(Instant.now());

        Jogador salvo = metrics.medircriacao(() ->repository.save(novoJogador));

        logs("jogador_Cadastrado","Jogador","SUCESSO","jogador_Cadastrado",salvo.getId(),start);

        metrics.incrementarJogadoresCriados();
        return jogadorMapper.paraRespostaDTO(salvo);
    }

    @Transactional(readOnly = true)
    public PageResponseDTO<JogadorRespostaDTO> ListagemPaginado(int page, int size) {

        long start = System.currentTimeMillis();

        Page<Jogador> pageResult = repository.findAll(PageRequest.of(page, size, Sort.by("id")));
        Page<JogadorRespostaDTO> dtoPage = pageResult.map(jogadorMapper::paraRespostaDTO);

        businessEventLogger.logEvent("Lista_jogador_Paginado","Jogador",null,"SUCESSO");
        long duration = System.currentTimeMillis() - start;
        performanceLogger.logExecution("Lista_jogador_Paginado",duration);

        logs("Lista_jogador_Paginado","Jogador","SUCESSO","Lista_jogador_Paginado",start);

        return PageResponseDTO.of(dtoPage);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "jogador", key = "#id")
    public JogadorRespostaDTO findById(Long id) {

        long start = System.currentTimeMillis();

        JogadorRespostaDTO respostaDTO = jogadorMapper.paraRespostaDTO(repository.findById(id).orElseThrow(
                () -> new NotFoundException("Jogador nao encontrado id: " + id)));

        logs("Busca_Jogador_PorID","Jogador","SUCESSO","Busca_Jogador_PorID",respostaDTO.id(),start);

        return  respostaDTO;


    }

    @Transactional
    @CachePut(value = "jogador", key = "#result.id")
    public JogadorRespostaDTO AtualizarJogador(Long id, JogadorAtualizacaoDTO dto, boolean grupoLista) {

        long start = System.currentTimeMillis();

        Jogador jogador = repository.findById(id).orElseThrow(() -> new NotFoundException("Jogador nao encontrado id: " + id));

        jogador.setNome(dto.nome() != null? dto.nome():jogador.getNome());
        jogador.setEmail(dto.Email() != null ? dto.Email() : jogador.getEmail());
        jogador.setTelefone(dto.telefone() != null? dto.telefone() : jogador.getEmail());

        if (grupoLista && dto.grupo() != null && dto.grupo() != jogador.getGrupo()) {

            List<String> codinomes = client.BuscaPorGrupo(dto.grupo().name());
            Optional<String> escolha = codinomes.stream()
                    .filter(c -> repository.findByCodinomeAndGrupo(c, dto.grupo()).isEmpty())
                    .findFirst();
            if (escolha.isEmpty()) {
                log.info("Sem codinomes disponives para o grupo" + dto.grupo());
                throw new NoAvailableCodinomeException("A lista " + dto.grupo() + " não possui codinomes disponíveis.");
            }
            jogador.setGrupo(dto.grupo());
            jogador.setCodinome(escolha.get());
        }

        jogador.setUpdatedAt(Instant.now());
        Jogador jogadorAtualizado = repository.save(jogador);

        logs("Jogador_Atualização","Jogador","SUCESSO","Jogador_Atualização",jogadorAtualizado.getId(),start);


        return jogadorMapper.paraRespostaDTO(jogadorAtualizado);
    }


    @Transactional
    @CacheEvict(value = "jogador", key = "#id")
    public void remover(Long id) {
        long start = System.currentTimeMillis();

        repository.deleteById(repository.findById(id).orElseThrow(() -> new NotFoundException("Jogador nao encontrado id: " + id)).getId());

        businessEventLogger.logEvent("jogador_remoção","Jogador",id,"SUCESSO");
        long duration = System.currentTimeMillis() - start;
        performanceLogger.logExecution("Jogador_remoção",duration);
    }

    public void logs(String evento, String entidade,String status,String operacao, long start){

        businessEventLogger.logEvent( evento, entidade, null, status);
        long duration = System.currentTimeMillis() - start;
        performanceLogger.logExecution("Listagem_Paginada",duration);

    }

    public void logs(String evento, String entidade,String status,String operacao,Long idEntidade, long start){

        businessEventLogger.logEvent( evento, entidade, idEntidade, status);
        long duration = System.currentTimeMillis() - start;
        performanceLogger.logExecution(operacao,duration);

    }

}
