package school.cesar.bilhetepass.infraestrutura.vendas.pedido;

import java.math.BigDecimal;
import java.time.Instant;

import org.jspecify.annotations.Nullable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "EST_ESTORNO")
public class EstornoJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "EST_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "PED_ID", updatable = false)
	@NotNull
	private Long pedido;

	@Column(name = "EST_VALOR", updatable = false)
	@NotNull
	private BigDecimal valor;

	@Column(name = "EST_REGISTRADO_EM", updatable = false)
	@NotNull
	private Instant registradoEm;

	protected EstornoJpa() {
	}

	public EstornoJpa(@Nullable Long identificador, Long pedido, BigDecimal valor, Instant registradoEm) {
		this.identificador = identificador;
		this.pedido = pedido;
		this.valor = valor;
		this.registradoEm = registradoEm;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public Long getPedido() {
		return pedido;
	}

	public BigDecimal getValor() {
		return valor;
	}

	public Instant getRegistradoEm() {
		return registradoEm;
	}
}
