package cadastro.jogadores.jogador.observability;

import cadastro.jogadores.jogador.repository.JogadorRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

@Component
public class JogadorMetrics {

    private final Counter JogadoresCriados;
    private final Timer tempoCriacao;

    public JogadorMetrics(MeterRegistry meterRegistry, JogadorRepository repositorio) {

        this.JogadoresCriados = Counter.builder(
                        "observabilidade_jogadores_criados"
                )
                .description("Quantidade de jogadores criados")
                .register(meterRegistry);

        this.tempoCriacao = Timer.builder(
                        "observabilidade_criacao_tempo"
                )
                .description("Tempo de processamento de uma criacao")
                .publishPercentiles(0.5, 0.95, 0.99)
                .publishPercentileHistogram()
                .register(meterRegistry);

        Gauge.builder(
                        "observabilidade_Jogadores_armazenadas",
                        repositorio,
                        JogadorRepository::count
                )
                .description("Quantidade atual de jogadores armazenados")
                .register(meterRegistry);
    }

    public <T> T medircriacao(java.util.function.Supplier<T> operacao) {

        return tempoCriacao.record(operacao);
    }

    public void incrementarJogadoresCriados() {

        JogadoresCriados.increment();
    }
}
