package school.cesar.bilhetepass.dominio.eventos.evento;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IEntidade;
import school.cesar.bilhetepass.dominio.Dinheiro;

public final class Cupom implements IEntidade<CupomCodigo> {
	public static final String LIMITE_ESGOTADO_MODELO = "O cupom %s esgotou o limite de usos";

	private final CupomCodigo codigo;
	private final TipoDesconto tipoDesconto;
	private final Optional<Dinheiro> valorDesconto;
	private final Optional<BigDecimal> percentualDesconto;
	private final int limiteDeUsos;
	private final int usos;
	private final Periodo vigencia;

	public Cupom(CupomCodigo codigo, TipoDesconto tipoDesconto, Optional<Dinheiro> valorDesconto,
			Optional<BigDecimal> percentualDesconto, int limiteDeUsos, Optional<Integer> usos, Periodo vigencia) {
		this.codigo = Objects.requireNonNull(codigo);
		this.tipoDesconto = Objects.requireNonNull(tipoDesconto);
		this.valorDesconto = Objects.requireNonNull(valorDesconto);
		this.percentualDesconto = Objects.requireNonNull(percentualDesconto);
		this.limiteDeUsos = limiteDeUsos;
		this.usos = Objects.requireNonNull(usos).orElse(0);
		this.vigencia = Objects.requireNonNull(vigencia);

		Validate.isTrue(limiteDeUsos > 0, "O limite de usos do cupom deve ser positivo");
		Validate.isTrue(this.usos >= 0 && this.usos <= limiteDeUsos, "Usos do cupom fora do limite");

		if (tipoDesconto == TipoDesconto.VALOR) {
			Validate.isTrue(valorDesconto.isPresent(), "Cupom de desconto por valor sem valor de desconto");
		} else {
			Validate.isTrue(percentualDesconto.isPresent(), "Cupom de desconto percentual sem percentual");
		}
	}

	public Dinheiro descontoSobre(Dinheiro valor) {
		Objects.requireNonNull(valor);

		if (tipoDesconto == TipoDesconto.VALOR) {
			return valorDesconto.orElseThrow();
		}
		return valor.percentual(percentualDesconto.orElseThrow());
	}

	public boolean disponivel() {
		return usos < limiteDeUsos;
	}

	@Override
	public Optional<CupomCodigo> getIdentificador() {
		return Optional.of(codigo);
	}

	public TipoDesconto getTipoDesconto() {
		return tipoDesconto;
	}

	public Optional<Dinheiro> getValorDesconto() {
		return valorDesconto;
	}

	public Optional<BigDecimal> getPercentualDesconto() {
		return percentualDesconto;
	}

	public int getLimiteDeUsos() {
		return limiteDeUsos;
	}

	public int getUsos() {
		return usos;
	}

	public Periodo getVigencia() {
		return vigencia;
	}
}
