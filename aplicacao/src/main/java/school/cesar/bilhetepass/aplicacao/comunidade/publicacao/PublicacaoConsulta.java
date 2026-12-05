package school.cesar.bilhetepass.aplicacao.comunidade.publicacao;

import java.util.Optional;
import java.util.Objects;
import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

public final class PublicacaoConsulta extends Consulta<PublicacaoOrdenacao> {
	private final Optional<String> evento;

	public PublicacaoConsulta(Optional<PublicacaoOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> evento) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.evento = Objects.requireNonNull(evento);
	}

	public Optional<String> getEvento() {
		return evento;
	}
}
