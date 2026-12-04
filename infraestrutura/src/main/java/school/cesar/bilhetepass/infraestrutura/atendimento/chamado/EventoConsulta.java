package school.cesar.bilhetepass.infraestrutura.atendimento.chamado;

import java.time.LocalDate;
import java.util.Objects;

import org.springframework.stereotype.Component;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import school.cesar.bilhetepass.dominio.atendimento.chamado.EventoIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.chamado.spi.IEventoConsulta;
import school.cesar.bilhetepass.infraestrutura.eventos.evento.IEventoRepositorioJpa;

@Component("eventoConsultaAtendimento")
public class EventoConsulta implements IEventoConsulta {
	private final IEventoRepositorioJpa repositorioJpa;

	public EventoConsulta(IEventoRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	public LocalDate buscarData(EventoIdentificador evento) {
		Objects.requireNonNull(evento);

		return repositorioJpa.findById(evento.toString())
				.orElseThrow(() -> new AgregadoInexistenteExcecao(
						"Não existe evento com o identificador " + evento))
				.getInicio().toLocalDate();
	}
}
