package school.cesar.bilhetepass.infraestrutura;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RelogioConfiguracao {
	@Bean
	public Clock relogio() {
		return Clock.systemDefaultZone();
	}
}
