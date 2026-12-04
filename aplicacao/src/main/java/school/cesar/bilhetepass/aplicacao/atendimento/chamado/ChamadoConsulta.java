package school.cesar.bilhetepass.aplicacao.atendimento.chamado;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;
import school.cesar.bilhetepass.dominio.atendimento.chamado.SituacaoChamado;
import school.cesar.bilhetepass.dominio.atendimento.chamado.TipoChamado;

public final class ChamadoConsulta extends Consulta<ChamadoOrdenacao> {
	private final Optional<String> comprador;
	private final Optional<TipoChamado> tipo;
	private final Optional<SituacaoChamado> situacao;

	public ChamadoConsulta(Optional<ChamadoOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> comprador,
			Optional<TipoChamado> tipo, Optional<SituacaoChamado> situacao) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);

		this.comprador = Objects.requireNonNull(comprador);
		this.tipo = Objects.requireNonNull(tipo);
		this.situacao = Objects.requireNonNull(situacao);
	}

	public Optional<String> getComprador() {
		return comprador;
	}

	public Optional<TipoChamado> getTipo() {
		return tipo;
	}

	public Optional<SituacaoChamado> getSituacao() {
		return situacao;
	}
}
