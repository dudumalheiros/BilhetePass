package school.cesar.bilhetepass.infraestrutura.vendas.pedido;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import org.hibernate.annotations.ColumnDefault;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoIngresso;

@Entity
@Table(name = "ING_INGRESSO")
public class PedidoIngressoJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ING_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "LOT_ID")
	@Size(max = 40)
	private @Nullable String lote;

	@Column(name = "ING_CORTESIA", nullable = false, columnDefinition = "boolean default false")
	private boolean cortesia;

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

	@Enumerated(EnumType.STRING)
	@Column(name = "ING_SITUACAO", length = 20)
	@ColumnDefault("'VALIDO'")
	@NotNull
	private SituacaoIngresso situacao = SituacaoIngresso.VALIDO;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "COS_CODIGO_SUBSTITUIDO", joinColumns = @JoinColumn(name = "ING_ID"))
	@OrderColumn(name = "COS_IX")
	@Column(name = "COS_CODIGO")
	private List<String> codigosSubstituidos = new ArrayList<>();

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "CHK_CHECKIN", joinColumns = @JoinColumn(name = "ING_ID"))
	@OrderColumn(name = "CHK_IX")
	private List<CheckinJpa> checkins = new ArrayList<>();

	protected PedidoIngressoJpa() {
	}

	public PedidoIngressoJpa(@Nullable Long identificador, String lote, @Nullable String categoria, BigDecimal preco,
			@Nullable String titularNome, @Nullable String titularContato, @Nullable String codigoValidacao,
			boolean invalido, SituacaoIngresso situacao, List<String> codigosSubstituidos,
			List<CheckinJpa> checkins) {
		this.identificador = identificador;
		this.cortesia = "CORTESIA".equals(categoria) && "CORTESIA".equals(lote) && preco.signum() == 0;
		this.lote = cortesia ? null : lote;
		this.categoria = categoria;
		this.preco = preco;
		this.titularNome = titularNome;
		this.titularContato = titularContato;
		this.codigoValidacao = codigoValidacao;
		this.invalido = invalido;
		this.situacao = situacao;
		this.codigosSubstituidos = new ArrayList<>(codigosSubstituidos);
		this.checkins = new ArrayList<>(checkins);
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public String getLote() {
		return cortesia ? "CORTESIA" : java.util.Objects.requireNonNull(lote);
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

	public SituacaoIngresso getSituacao() {
		return situacao;
	}

	public List<String> getCodigosSubstituidos() {
		return codigosSubstituidos;
	}

	public List<CheckinJpa> getCheckins() {
		return checkins;
	}

	/** Invalida o ingresso, por exemplo, pelo cancelamento do evento ou por reembolso do pedido. */
	public void invalidar() {
		invalido = true;
		if (situacao == SituacaoIngresso.VALIDO || situacao == SituacaoIngresso.UTILIZADO) {
			situacao = SituacaoIngresso.INVALIDADO;
		}
	}
}
