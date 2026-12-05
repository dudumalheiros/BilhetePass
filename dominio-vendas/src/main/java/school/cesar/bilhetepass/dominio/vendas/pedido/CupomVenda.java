package school.cesar.bilhetepass.dominio.vendas.pedido;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * Visão do cupom, de propriedade do subdomínio eventos, necessária às regras
 * de venda.
 */
public final class CupomVenda implements IObjetoValor {
	private final CupomCodigo codigo;
	private final TipoDesconto tipo;
	private final BigDecimal valor;
	private final boolean ativo;
	private final Instant inicio;
	private final Instant validade;
	private final int usosDisponiveis;

	public CupomVenda(CupomCodigo codigo, TipoDesconto tipo, BigDecimal valor, boolean ativo, Instant validade,
			int usosDisponiveis) {
		this(codigo, tipo, valor, ativo, Instant.MIN, validade, usosDisponiveis);
	}

	public CupomVenda(CupomCodigo codigo, TipoDesconto tipo, BigDecimal valor, boolean ativo, Instant inicio,
			Instant validade, int usosDisponiveis) {
		this.inicio = Objects.requireNonNull(inicio);
		Validate.isTrue(inicio.isBefore(validade), "Período de campanha inválido");
		this.codigo = Objects.requireNonNull(codigo);
		this.tipo = Objects.requireNonNull(tipo);
		this.valor = Objects.requireNonNull(valor);
		Validate.isTrue(valor.signum() > 0, "O valor do cupom deve ser maior que zero");
		this.ativo = ativo;
		this.validade = Objects.requireNonNull(validade);
		Validate.isTrue(usosDisponiveis >= 0, "Os usos disponíveis do cupom não podem ser negativos");
		this.usosDisponiveis = usosDisponiveis;
	}

	public Dinheiro descontoSobre(Dinheiro subtotal) {
		Objects.requireNonNull(subtotal);

		return switch (tipo) {
		case PERCENTUAL -> subtotal.percentual(valor);
		case VALOR_FIXO -> new Dinheiro(valor);
		};
	}

	public boolean isVigente(Instant agora) {
		Objects.requireNonNull(agora);

		return !agora.isBefore(inicio) && agora.isBefore(validade);
	}

	public CupomCodigo getCodigo() {
		return codigo;
	}

	public TipoDesconto getTipo() {
		return tipo;
	}

	public BigDecimal getValor() {
		return valor;
	}

	public boolean isAtivo() {
		return ativo;
	}

	public Instant getValidade() {
		return validade;
	}

	public int getUsosDisponiveis() {
		return usosDisponiveis;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (this == objeto) {
			return true;
		}
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (CupomVenda) objeto;
		return codigo.equals(outro.codigo) && tipo == outro.tipo && valor.compareTo(outro.valor) == 0
				&& ativo == outro.ativo && inicio.equals(outro.inicio) && validade.equals(outro.validade)
				&& usosDisponiveis == outro.usosDisponiveis;
	}

	@Override
	public int hashCode() {
		return Objects.hash(codigo, tipo, valor.stripTrailingZeros(), ativo, inicio, validade, usosDisponiveis);
	}
}
