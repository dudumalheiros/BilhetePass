package school.cesar.bilhetepass.aplicacao.vendas.pedido;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;
import school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoPedido;

public final class PedidoConsulta extends Consulta<PedidoOrdenacao> {
	private final Optional<String> comprador;
	private final Optional<String> evento;
	private final Optional<SituacaoPedido> situacao;

	public PedidoConsulta(Optional<PedidoOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> comprador,
			Optional<String> evento, Optional<SituacaoPedido> situacao) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);

		this.comprador = Objects.requireNonNull(comprador);
		this.evento = Objects.requireNonNull(evento);
		this.situacao = Objects.requireNonNull(situacao);
	}

	public Optional<String> getComprador() {
		return comprador;
	}

	public Optional<String> getEvento() {
		return evento;
	}

	public Optional<SituacaoPedido> getSituacao() {
		return situacao;
	}

	/**
	 * Devolve uma consulta equivalente restrita aos pedidos do comprador.
	 */
	public PedidoConsulta restritaAoComprador(String novoComprador) {
		Objects.requireNonNull(novoComprador);

		return new PedidoConsulta(getOrdenacao(), Optional.of(isDescendente()), Optional.of(getIndicePagina()),
				Optional.of(getTamanhoPagina()), Optional.of(novoComprador), evento, situacao);
	}
}
