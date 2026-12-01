package school.cesar.bilhetepass.infra;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import school.cesar.bilhetepass.aplicacao.LiberarReservasExpiradas;
import school.cesar.bilhetepass.aplicacao.ReservarIngressos;
import school.cesar.bilhetepass.dominio.bilheteria.LoteRepository;

import java.time.Clock;

@Configuration
class ConfiguracaoDeCasosDeUso {
    @Bean
    Clock relogio() { return Clock.systemDefaultZone(); }

    @Bean
    ReservarIngressos reservarIngressos(LoteRepository lotes, Clock relogio) {
        return new ReservarIngressos(lotes, relogio);
    }

    @Bean
    LiberarReservasExpiradas liberarReservasExpiradas(LoteRepository lotes, Clock relogio) {
        return new LiberarReservasExpiradas(lotes, relogio);
    }
}
