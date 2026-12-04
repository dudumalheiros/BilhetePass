package school.cesar.bilhetepass.aplicacao.eventos.evento;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;
import school.cesar.bilhetepass.dominio.eventos.evento.SituacaoEvento;

public final class EventoConsulta extends Consulta<EventoOrdenacao> {
	private final Optional<String> nome;
	private final Optional<SituacaoEvento> situacao;

	public EventoConsulta(Optional<EventoOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> nome,
			Optional<SituacaoEvento> situacao) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);

		this.nome = Objects.requireNonNull(nome);
		this.situacao = Objects.requireNonNull(situacao);
	}

	public Optional<String> getNome() {
		return nome;
	}

	public Optional<SituacaoEvento> getSituacao() {
		return situacao;
	}
}
