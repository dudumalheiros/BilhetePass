package school.cesar.bilhetepass.infraestrutura.vendas.pedido;

import java.math.BigDecimal;

import org.jspecify.annotations.Nullable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "ING_INGRESSO")
public class PedidoIngressoJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ING_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "LOT_ID")
	@NotNull
	@Size(max = 40)
	private String lote;

	@Column(name = "ING_CATEGORIA")
	@Size(max = 50)
	private @Nullable String categoria;

	@Column(name = "ING_PRECO")
	@NotNull
	private BigDecimal preco;

	@Column(name = "ING_TITULAR_NM")
	@Size(max = 100)
	private @Nullable String titularNome;

	@Column(name = "ING_TITULAR_EMAIL")
	@Size(max = 200)
	private @Nullable String titularContato;

	@Column(name = "ING_CODIGO_VALIDACAO")
	@Size(max = 50)
	private @Nullable String codigoValidacao;

	@Column(name = "ING_INVALIDO")
	@NotNull
	private boolean invalido;

	protected PedidoIngressoJpa() {
	}

	public PedidoIngressoJpa(@Nullable Long identificador, String lote, @Nullable String categoria, BigDecimal preco,
			@Nullable String titularNome, @Nullable String titularContato, @Nullable String codigoValidacao,
			boolean invalido) {
		this.identificador = identificador;
		this.lote = lote;
		this.categoria = categoria;
		this.preco = preco;
		this.titularNome = titularNome;
		this.titularContato = titularContato;
		this.codigoValidacao = codigoValidacao;
		this.invalido = invalido;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public String getLote() {
		return lote;
	}

	public @Nullable String getCategoria() {
		return categoria;
	}

	public BigDecimal getPreco() {
		return preco;
	}

	public @Nullable String getTitularNome() {
		return titularNome;
	}

	public @Nullable String getTitularContato() {
		return titularContato;
	}

	public @Nullable String getCodigoValidacao() {
		return codigoValidacao;
	}

	public boolean isInvalido() {
		return invalido;
	}

	public void invalidar() {
		invalido = true;
	}
}
