package school.cesar.bilhetepass.infraestrutura;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import school.cesar.bilhetepass.dominio.eventos.evento.spi.IEventoRepositorio;
import school.cesar.bilhetepass.dominio.eventos.evento.spi.IMovimentacaoOferta;
import school.cesar.bilhetepass.dominio.eventos.programacaodoevento.ProgramacaoDoEventoServico;
import school.cesar.bilhetepass.dominio.eventos.programacaodoevento.spi.IProgramacaoDoEventoRepositorio;

/**
 * Registra o serviço da programação do evento, que não é um serviço de agregado
 * do D5 e por isso não é registrado automaticamente.
 */
@Configuration
public class ProgramacaoDoEventoConfiguracao {
	@Bean
	public ProgramacaoDoEventoServico programacaoDoEventoServico(IEventoRepositorio eventos,
			IProgramacaoDoEventoRepositorio grades, ISegurancaServico seguranca, IMovimentacaoOferta acesso) {
		return new ProgramacaoDoEventoServico(eventos, grades, seguranca, acesso);
	}
}
