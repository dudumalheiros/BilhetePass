package school.cesar.bilhetepass.dominio.vendas.pedido;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class PedidoIngresso implements IObjetoValor {
	public static final String CATEGORIA_MEIA_ENTRADA = "Meia-entrada";

	private final LoteIdentificador lote;
	private final Optional<String> categoria;
	private final Dinheiro preco;
	private final Optional<Titular> titular;
	private final Optional<CodigoValidacao> codigoValidacao;

	public PedidoIngresso(LoteIdentificador lote, Optional<String> categoria, Dinheiro preco, Optional<Titular> titular,
			Optional<CodigoValidacao> codigoValidacao) {
		this.lote = Objects.requireNonNull(lote);
		this.categoria = Objects.requireNonNull(categoria);
		this.categoria.ifPresent(c -> Validate.notBlank(c, "Categoria do ingresso em branco"));
		this.preco = Objects.requireNonNull(preco);
		this.titular = Objects.requireNonNull(titular);
		this.codigoValidacao = Objects.requireNonNull(codigoValidacao);
	}

	public static PedidoIngresso reservar(LoteVenda lote, Optional<String> categoria) {
		Objects.requireNonNull(lote);
		Objects.requireNonNull(categoria);

		var meiaEntrada = categoria.filter(CATEGORIA_MEIA_ENTRADA::equals).isPresent();
		var preco = meiaEntrada ? lote.getPreco().metade() : lote.getPreco();
		return new PedidoIngresso(lote.getIdentificador(), categoria, preco, Optional.empty(), Optional.empty());
	}

	public PedidoIngresso comTitular(Titular novoTitular) {
		Objects.requireNonNull(novoTitular);

		return new PedidoIngresso(lote, categoria, preco, Optional.of(novoTitular), codigoValidacao);
	}

	public PedidoIngresso emitir() {
		Validate.validState(titular.isPresent(), "O ingresso não possui titular");

		return new PedidoIngresso(lote, categoria, preco, titular, Optional.of(CodigoValidacao.gerar()));
	}

	public LoteIdentificador getLote() {
		return lote;
	}

	public Optional<String> getCategoria() {
		return categoria;
	}

	public Dinheiro getPreco() {
		return preco;
	}

	public Optional<Titular> getTitular() {
		return titular;
	}

	public Optional<CodigoValidacao> getCodigoValidacao() {
		return codigoValidacao;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (this == objeto) {
			return true;
		}
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (PedidoIngresso) objeto;
		return lote.equals(outro.lote) && categoria.equals(outro.categoria) && preco.equals(outro.preco)
				&& titular.equals(outro.titular) && codigoValidacao.equals(outro.codigoValidacao);
	}

	@Override
	public int hashCode() {
		return Objects.hash(lote, categoria, preco, titular, codigoValidacao);
	}
}
