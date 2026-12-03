package school.cesar.bilhetepass.dominio.vendas.pedido;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class SelecaoIngresso implements IObjetoValor {
	public static final String QUANTIDADE_INVALIDA = "A quantidade deve ser maior que zero";

	private final LoteIdentificador lote;
	private final int quantidade;
	private final Optional<String> categoria;

	public SelecaoIngresso(LoteIdentificador lote, int quantidade, Optional<String> categoria) {
		this.lote = Objects.requireNonNull(lote);
		Validate.isTrue(quantidade >= 1, QUANTIDADE_INVALIDA);
		this.quantidade = quantidade;
		this.categoria = Objects.requireNonNull(categoria);
		this.categoria.ifPresent(c -> Validate.notBlank(c, "Categoria do ingresso em branco"));
	}

	public LoteIdentificador getLote() {
		return lote;
	}

	public int getQuantidade() {
		return quantidade;
	}

	public Optional<String> getCategoria() {
		return categoria;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (this == objeto) {
			return true;
		}
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (SelecaoIngresso) objeto;
		return lote.equals(outro.lote) && quantidade == outro.quantidade && categoria.equals(outro.categoria);
	}

	@Override
	public int hashCode() {
		return Objects.hash(lote, quantidade, categoria);
	}
}
