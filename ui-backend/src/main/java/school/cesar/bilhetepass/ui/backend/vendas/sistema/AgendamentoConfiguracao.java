package school.cesar.bilhetepass.ui.backend.vendas.sistema;

import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

/**
 * Tarefas periódicas de vendas: expiração de reservas e de ofertas da fila de
 * espera vencidas (F001, RN004 e RN015).
 */
@Configuration
@EnableScheduling
public class AgendamentoConfiguracao {
	private static final Logger REGISTRO = LoggerFactory.getLogger(AgendamentoConfiguracao.class);

	private final SistemaVendas sistema;

	public AgendamentoConfiguracao(SistemaVendas sistema) {
		this.sistema = Objects.requireNonNull(sistema);
	}

	@Scheduled(initialDelayString = "${bilhetepass.vendas.expiracao.intervalo-ms:30000}", fixedDelayString = "${bilhetepass.vendas.expiracao.intervalo-ms:30000}")
	void expirar() {
		var reservas = sistema.expirarReservasVencidas();
		var ofertas = sistema.expirarOfertasVencidas();
		if (reservas > 0 || ofertas > 0) {
			REGISTRO.info("Expiradas {} reservas e {} ofertas da fila de espera", reservas, ofertas);
		}
	}
}
