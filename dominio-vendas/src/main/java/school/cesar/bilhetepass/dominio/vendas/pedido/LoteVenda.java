package school.cesar.bilhetepass.dominio.vendas.pedido;

import java.time.Instant;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * Visão do lote, de propriedade do subdomínio eventos, necessária às regras de
 * venda.
 */
public final class LoteVenda implements IObjetoValor {
	private final LoteIdentificador identificador;
	private final EventoIdentificador evento;
	private final int quantidade;
	private final Dinheiro preco;
	private final Instant inicio;
	private final Instant fim;
	private final boolean encerrado;

	public LoteVenda(LoteIdentificador identificador, EventoIdentificador evento, int quantidade, Dinheiro preco,
			Instant inicio, Instant fim) {
		this(identificador, evento, quantidade, preco, inicio, fim, false);
	}

	public LoteVenda(LoteIdentificador identificador, EventoIdentificador evento, int quantidade, Dinheiro preco,
			Instant inicio, Instant fim, boolean encerrado) {
		this.encerrado = encerrado;
		this.identificador = Objects.requireNonNull(identificador);
		this.evento = Objects.requireNonNull(evento);
		Validate.isTrue(quantidade >= 0, "A quantidade do lote não pode ser negativa");
		this.quantidade = quantidade;
		this.preco = Objects.requireNonNull(preco);
		this.inicio = Objects.requireNonNull(inicio);
		this.fim = Objects.requireNonNull(fim);
		Validate.isTrue(inicio.isBefore(fim), "O início da vigência do lote deve ser anterior ao fim");
	}

	public boolean isVigente(Instant agora) {
		Objects.requireNonNull(agora);

		return !encerrado && !agora.isBefore(inicio) && agora.isBefore(fim);
	}

	public int livres(int unidadesEmPedidos, int unidadesOfertadas) {
		return Math.max(0, quantidade - unidadesEmPedidos - unidadesOfertadas);
	}

	public LoteIdentificador getIdentificador() {
		return identificador;
	}

	public EventoIdentificador getEvento() {
		return evento;
	}

	public int getQuantidade() {
		return quantidade;
	}

	public Dinheiro getPreco() {
		return preco;
	}

	public Instant getInicio() {
		return inicio;
	}

	public Instant getFim() {
		return fim;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (this == objeto) {
			return true;
		}
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (LoteVenda) objeto;
		return identificador.equals(outro.identificador) && evento.equals(outro.evento)
				&& quantidade == outro.quantidade && preco.equals(outro.preco) && inicio.equals(outro.inicio)
				&& fim.equals(outro.fim) && encerrado == outro.encerrado;
	}

	@Override
	public int hashCode() {
		return Objects.hash(identificador, evento, quantidade, preco, inicio, fim, encerrado);
	}
}
