package school.cesar.bilhetepass.dominio.vendas.pedido;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class Dinheiro implements IObjetoValor, Comparable<Dinheiro> {
	public static final Dinheiro ZERO = new Dinheiro(BigDecimal.ZERO);

	private static final int ESCALA = 2;
	private static final BigDecimal CEM = BigDecimal.valueOf(100);

	private final BigDecimal valor;

	public Dinheiro(BigDecimal valor) {
		Objects.requireNonNull(valor);
		Validate.isTrue(valor.signum() >= 0, "O valor em dinheiro não pode ser negativo");

		this.valor = valor.setScale(ESCALA, RoundingMode.HALF_UP);
	}

	public Dinheiro somar(Dinheiro outro) {
		Objects.requireNonNull(outro);

		return new Dinheiro(valor.add(outro.valor));
	}

	public Dinheiro subtrairLimitadoAZero(Dinheiro outro) {
		Objects.requireNonNull(outro);

		return new Dinheiro(valor.subtract(outro.valor).max(BigDecimal.ZERO));
	}

	public Dinheiro metade() {
		return new Dinheiro(valor.divide(BigDecimal.TWO, ESCALA, RoundingMode.HALF_UP));
	}

	public Dinheiro percentual(BigDecimal percentual) {
		Objects.requireNonNull(percentual);
		Validate.isTrue(percentual.signum() >= 0 && percentual.compareTo(CEM) <= 0,
				"O percentual deve estar entre 0 e 100");

		return new Dinheiro(valor.multiply(percentual).divide(CEM, ESCALA, RoundingMode.HALF_UP));
	}

	public BigDecimal getValor() {
		return valor;
	}

	@Override
	public int compareTo(Dinheiro outro) {
		return valor.compareTo(outro.valor);
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (this == objeto) {
			return true;
		}
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		return valor.equals(((Dinheiro) objeto).valor);
	}

	@Override
	public int hashCode() {
		return valor.hashCode();
	}

	@Override
	public String toString() {
		return valor.toPlainString();
	}
}
