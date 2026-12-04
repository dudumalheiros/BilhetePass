package school.cesar.bilhetepass.infraestrutura.vendas.pedido;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import school.cesar.bilhetepass.dominio.vendas.pedido.FormaPagamento;
import school.cesar.bilhetepass.dominio.vendas.pedido.Pedido;
import school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoPedido;

@Entity
@Table(name = "PED_PEDIDO")
public class PedidoJpa implements IAgregadoJpa<Pedido> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "PED_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "PED_COMPRADOR", updatable = false)
	@NotNull
	@Size(max = 100)
	private String comprador;

	@Column(name = "EVE_ID", updatable = false)
	@NotNull
	@Size(max = 40)
	private String evento;

	@Column(name = "CUP_CD")
	@Size(max = 40)
	private @Nullable String cupom;

	@Column(name = "PED_DESCONTO")
	@NotNull
	private BigDecimal desconto;

	@Column(name = "PED_CRIADO_EM", updatable = false)
	@NotNull
	private Instant criadoEm;

	@Enumerated(EnumType.STRING)
	@Column(name = "PED_SITUACAO", length = 30)
	@NotNull
	private SituacaoPedido situacao;

	@Enumerated(EnumType.STRING)
	@Column(name = "PED_FORMA_PAGAMENTO", length = 20)
	private @Nullable FormaPagamento formaPagamento;

	@Column(name = "PED_COBRANCA_PIX_GERADA")
	@NotNull
	private boolean cobrancaPixGerada;

	@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@JoinColumn(name = "PED_ID")
	@OrderColumn(name = "ING_IX")
	private List<PedidoIngressoJpa> ingressos;

	protected PedidoJpa() {
		ingressos = new ArrayList<>();
	}

	public PedidoJpa(@Nullable Long identificador, String comprador, String evento, @Nullable String cupom,
			BigDecimal desconto, Instant criadoEm, SituacaoPedido situacao, @Nullable FormaPagamento formaPagamento,
			boolean cobrancaPixGerada, List<PedidoIngressoJpa> ingressos) {
		this.identificador = identificador;
		this.comprador = comprador;
		this.evento = evento;
		this.cupom = cupom;
		this.desconto = desconto;
		this.criadoEm = criadoEm;
		this.situacao = situacao;
		this.formaPagamento = formaPagamento;
		this.cobrancaPixGerada = cobrancaPixGerada;
		this.ingressos = new ArrayList<>(ingressos);
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public String getComprador() {
		return comprador;
	}

	public String getEvento() {
		return evento;
	}

	public @Nullable String getCupom() {
		return cupom;
	}

	public BigDecimal getDesconto() {
		return desconto;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

	public SituacaoPedido getSituacao() {
		return situacao;
	}

	public @Nullable FormaPagamento getFormaPagamento() {
		return formaPagamento;
	}

	public boolean isCobrancaPixGerada() {
		return cobrancaPixGerada;
	}

	public List<PedidoIngressoJpa> getIngressos() {
		return ingressos;
	}
}
