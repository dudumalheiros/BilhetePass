package school.cesar.bilhetepass.aplicacao.vendas.pedido;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;
import school.cesar.bilhetepass.dominio.vendas.pedido.FormaPagamento;
import school.cesar.bilhetepass.dominio.vendas.pedido.Pedido;
import school.cesar.bilhetepass.dominio.vendas.pedido.PedidoIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoPedido;

public final class PedidoProjecao implements IProjecao<Pedido> {
	private final PedidoIdentificador identificador;
	private final String comprador;
	private final String evento;
	private final String eventoNome;
	private final SituacaoPedido situacao;
	private final Optional<FormaPagamento> formaPagamento;
	private final Instant criadoEm;
	private final int quantidade;
	private final BigDecimal total;

	public PedidoProjecao(PedidoIdentificador identificador, String comprador, String evento, String eventoNome,
			SituacaoPedido situacao, Optional<FormaPagamento> formaPagamento, Instant criadoEm, int quantidade,
			BigDecimal total) {
		this.identificador = Objects.requireNonNull(identificador);
		this.comprador = Objects.requireNonNull(comprador);
		this.evento = Objects.requireNonNull(evento);
		this.eventoNome = Objects.requireNonNull(eventoNome);
		this.situacao = Objects.requireNonNull(situacao);
		this.formaPagamento = Objects.requireNonNull(formaPagamento);
		this.criadoEm = Objects.requireNonNull(criadoEm);
		this.quantidade = quantidade;
		this.total = Objects.requireNonNull(total);
	}

	public PedidoProjecao(String identificador, String comprador, String evento, String eventoNome,
			SituacaoPedido situacao, @Nullable FormaPagamento formaPagamento, Instant criadoEm, long quantidade,
			BigDecimal total) {
		this(new PedidoIdentificador(identificador), comprador, evento, eventoNome, situacao,
				Optional.ofNullable(formaPagamento), criadoEm, Math.toIntExact(quantidade), total);
	}

	public PedidoIdentificador getIdentificador() {
		return identificador;
	}

	public String getComprador() {
		return comprador;
	}

	public String getEvento() {
		return evento;
	}

	public String getEventoNome() {
		return eventoNome;
	}

	public SituacaoPedido getSituacao() {
		return situacao;
	}

	public Optional<FormaPagamento> getFormaPagamento() {
		return formaPagamento;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

	public int getQuantidade() {
		return quantidade;
	}

	public BigDecimal getTotal() {
		return total;
	}
}
