package cadastro.jogadores.auth.observability;

import cadastro.jogadores.auth.repository.UserRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;


@Component
public class AuthMetrics {

    private final Counter autenticacoesCriadas;
    private final Timer tempoAutenticacao;

    public AuthMetrics(MeterRegistry meterRegistry, UserRepository repositorio) {

        this.autenticacoesCriadas = Counter.builder("observabilidade_autenticacoes_criadas")
                .description("Quantidade de autenticações realizadas")
                .register(meterRegistry);

        this.tempoAutenticacao = Timer.builder("observabilidade_autenticacao_tempo")
                .description("Tempo de processamento de uma autenticação")
                .publishPercentiles(0.5, 0.95, 0.99)
                .publishPercentileHistogram()
                .register(meterRegistry);

        Gauge.builder(
                        "observabilidade_usuarios_autenticacao_armazenados",
                        repositorio,
                        UserRepository::count
                )
                .description("Quantidade atual de usuarios cadastrados para autenticacao")
                .register(meterRegistry);
    }

    public <T> T medirAutenticacao(Supplier<T> operacao) {

        return tempoAutenticacao.record(operacao);
    }

    public void incrementarAutenticacoesCriadas() {

        autenticacoesCriadas.increment();
    }
}
