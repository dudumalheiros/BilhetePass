package school.cesar.bilhetepass.aplicacao.vendas.filaespera;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;
import school.cesar.bilhetepass.dominio.vendas.filaespera.SituacaoFilaEspera;

public final class FilaEsperaConsulta extends Consulta<FilaEsperaOrdenacao> {
	private final Optional<String> comprador;
	private final Optional<String> lote;
	private final Optional<SituacaoFilaEspera> situacao;

	public FilaEsperaConsulta(Optional<FilaEsperaOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> comprador,
			Optional<String> lote, Optional<SituacaoFilaEspera> situacao) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);

		this.comprador = Objects.requireNonNull(comprador);
		this.lote = Objects.requireNonNull(lote);
		this.situacao = Objects.requireNonNull(situacao);
	}

	public Optional<String> getComprador() {
		return comprador;
	}

	public Optional<String> getLote() {
		return lote;
	}

	public Optional<SituacaoFilaEspera> getSituacao() {
		return situacao;
	}

	/**
	 * Devolve uma consulta equivalente restrita às entradas do comprador.
	 */
	public FilaEsperaConsulta restritaAoComprador(String novoComprador) {
		Objects.requireNonNull(novoComprador);

		return new FilaEsperaConsulta(getOrdenacao(), Optional.of(isDescendente()), Optional.of(getIndicePagina()),
				Optional.of(getTamanhoPagina()), Optional.of(novoComprador), lote, situacao);
	}
}
