package school.cesar.bilhetepass.infraestrutura.comunidade;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;

import org.springframework.stereotype.Component;

import school.cesar.bilhetepass.dominio.comunidade.publicacao.spi.IEventoComunidadeConsulta;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;
import school.cesar.bilhetepass.infraestrutura.eventos.evento.IEventoRepositorioJpa;

/** Compara o término do evento com o relógio da aplicação, que pode ser simulado nas demonstrações. */
@Component
public class EventoComunidadeConsulta implements IEventoComunidadeConsulta {
	private final IEventoRepositorioJpa eventos;
	private final Clock relogio;

	public EventoComunidadeConsulta(IEventoRepositorioJpa eventos, Clock relogio) {
		this.eventos = Objects.requireNonNull(eventos);
		this.relogio = Objects.requireNonNull(relogio);
	}

	@Override
	public boolean encerrado(EventoIdentificador evento) {
		Objects.requireNonNull(evento);

		return eventos.findById(evento.toString())
				.map(e -> !LocalDateTime.now(relogio).isBefore(e.getTermino()))
				.orElse(false);
	}
}
