package school.cesar.bilhetepass.infraestrutura.eventos.evento;

import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;
import school.cesar.bilhetepass.aplicacao.eventos.evento.EventoConsulta;
import school.cesar.bilhetepass.aplicacao.eventos.evento.EventoOrdenacao;
import school.cesar.bilhetepass.aplicacao.eventos.evento.EventoProjecao;
import school.cesar.bilhetepass.aplicacao.eventos.evento.spi.IEventoAplicacaoRepositorio;

public class EventoAplicacaoRepositorio
		extends AgregadoAplicacaoRepositorioAbstrato<EventoProjecao, EventoOrdenacao, EventoConsulta>
		implements IEventoAplicacaoRepositorio {
	private final IEventoRepositorioJpa repositorioJpa;

	public EventoAplicacaoRepositorio(IEventoRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected Page<EventoProjecao> pesquisar(EventoConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);

		return repositorioJpa.pesquisar(paraLike(consulta.getNome()), consulta.getSituacao().orElse(null), pageable);
	}

	@Override
	protected String paraPropriedadeOrdenacao(EventoOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);

		return switch (ordenacao) {
			case IDENTIFICADOR -> "identificador";
			case NOME -> "nome";
			case INICIO -> "inicio";
			case SITUACAO -> "situacao";
		};
	}
}
