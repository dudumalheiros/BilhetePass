package school.cesar.bilhetepass.infraestrutura;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RelogioConfiguracao {
	/**
	 * Relógio do sistema. Para demonstrações, a propriedade
	 * {@code bilhetepass.relogio.simulado} (por exemplo, 2027-03-15T18:30:00) faz o
	 * relógio começar naquele instante e continuar andando normalmente.
	 */
	@Bean
	public Clock relogio(@Value("${bilhetepass.relogio.simulado:}") String simulado) {
		var sistema = Clock.systemDefaultZone();
		if (simulado.isBlank()) {
			return sistema;
		}
		var alvo = LocalDateTime.parse(simulado).atZone(sistema.getZone()).toInstant();
		return Clock.offset(sistema, Duration.between(sistema.instant(), alvo));
	}
}
