package school.cesar.bilhetepass.dominio.vendas.pedido;

import java.time.Instant;
import java.util.Objects;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * Resultado de uma leitura aceita na portaria: qual ingresso entrou e quando.
 */
public final class LeituraIngresso implements IObjetoValor {
	private final PedidoIdentificador pedido;
	private final int ingresso;
	private final Titular titular;
	private final LoteIdentificador lote;
	private final Instant registradoEm;

	public LeituraIngresso(PedidoIdentificador pedido, int ingresso, Titular titular, LoteIdentificador lote,
			Instant registradoEm) {
		this.pedido = Objects.requireNonNull(pedido);
		this.ingresso = ingresso;
		this.titular = Objects.requireNonNull(titular);
		this.lote = Objects.requireNonNull(lote);
		this.registradoEm = Objects.requireNonNull(registradoEm);
	}

	public PedidoIdentificador getPedido() {
		return pedido;
	}

	public int getIngresso() {
		return ingresso;
	}

	public Titular getTitular() {
		return titular;
	}

	public LoteIdentificador getLote() {
		return lote;
	}

	public Instant getRegistradoEm() {
		return registradoEm;
	}
}
