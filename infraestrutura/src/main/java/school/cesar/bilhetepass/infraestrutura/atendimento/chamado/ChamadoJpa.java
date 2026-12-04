package school.cesar.bilhetepass.infraestrutura.atendimento.chamado;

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
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import school.cesar.bilhetepass.dominio.atendimento.chamado.Chamado;
import school.cesar.bilhetepass.dominio.atendimento.chamado.ChamadoIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.chamado.DecisaoReembolso;
import school.cesar.bilhetepass.dominio.atendimento.chamado.EventoIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.chamado.PedidoIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.chamado.SituacaoChamado;
import school.cesar.bilhetepass.dominio.atendimento.chamado.MotivoReembolso;
import school.cesar.bilhetepass.dominio.atendimento.chamado.TipoChamado;

@Entity
@Table(name = "CHA_CHAMADO")
public class ChamadoJpa implements IAgregadoJpa<Chamado> {
	@Id
	@Column(name = "CHA_ID", updatable = false)
	@NotNull
	@Size(max = ChamadoIdentificador.TAMANHO)
	private String identificador;

	@Column(name = "PED_ID", updatable = false)
	@NotNull
	@Size(max = PedidoIdentificador.TAMANHO)
	private String pedido;

	@Column(name = "EVE_ID", updatable = false)
	@NotNull
	@Size(max = EventoIdentificador.TAMANHO)
	private String evento;

	@Column(name = "CHA_COMPRADOR", updatable = false)
	@NotNull
	@Size(max = 100)
	private String comprador;

	@Column(name = "CHA_ASSUNTO", length = 200)
	@NotNull
	@Size(max = 200)
	private String assunto;

	@Column(name = "CHA_MOTIVO", length = 40)
	@Enumerated(EnumType.STRING)
	private @Nullable MotivoReembolso motivo;

	@Enumerated(EnumType.STRING)
	@Column(name = "CHA_TIPO", length = 20, updatable = false)
	@NotNull
	private TipoChamado tipo;

	@Enumerated(EnumType.STRING)
	@Column(name = "CHA_SITUACAO", length = 20)
	@NotNull
	private SituacaoChamado situacao;

	@Column(name = "CHA_RESOLUCAO")
	@Size(max = 1000)
	private @Nullable String resolucao;

	@Enumerated(EnumType.STRING)
	@Column(name = "CHA_DECISAO", length = 20)
	private @Nullable DecisaoReembolso decisao;

	@Column(name = "CHA_VALOR_ESTORNADO")
	private @Nullable BigDecimal valorEstornado;

	@Column(name = "CHA_ABERTO_EM", updatable = false)
	@NotNull
	private Instant abertoEm;

	@Column(name = "CHA_DECIDIDO_EM")
	private @Nullable Instant decididoEm;

	@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@JoinColumn(name = "CHA_ID")
	@OrderColumn(name = "MSG_IX")
	private List<MensagemJpa> mensagens;

	protected ChamadoJpa() {
		assunto = "";
		mensagens = new ArrayList<>();
	}

	public ChamadoJpa(String identificador, String pedido, String evento, String comprador, String assunto,
			TipoChamado tipo, @Nullable MotivoReembolso motivo,
			SituacaoChamado situacao, @Nullable String resolucao, @Nullable DecisaoReembolso decisao,
			@Nullable BigDecimal valorEstornado, Instant abertoEm, @Nullable Instant decididoEm,
			List<MensagemJpa> mensagens) {
		this.identificador = identificador;
		this.pedido = pedido;
		this.evento = evento;
		this.comprador = comprador;
		this.assunto = assunto;
		this.tipo = tipo;
		this.motivo = motivo;
		this.situacao = situacao;
		this.resolucao = resolucao;
		this.decisao = decisao;
		this.valorEstornado = valorEstornado;
		this.abertoEm = abertoEm;
		this.decididoEm = decididoEm;
		this.mensagens = new ArrayList<>(mensagens);
	}

	public String getIdentificador() {
		return identificador;
	}

	public String getPedido() {
		return pedido;
	}

	public String getEvento() {
		return evento;
	}

	public String getComprador() {
		return comprador;
	}

	public String getAssunto() {
		return assunto;
	}

	public @Nullable MotivoReembolso getMotivo() {
		return motivo;
	}

	public TipoChamado getTipo() {
		return tipo;
	}

	public SituacaoChamado getSituacao() {
		return situacao;
	}

	public @Nullable String getResolucao() {
		return resolucao;
	}

	public @Nullable DecisaoReembolso getDecisao() {
		return decisao;
	}

	public @Nullable BigDecimal getValorEstornado() {
		return valorEstornado;
	}

	public Instant getAbertoEm() {
		return abertoEm;
	}

	public @Nullable Instant getDecididoEm() {
		return decididoEm;
	}

	public List<MensagemJpa> getMensagens() {
		return mensagens;
	}
}
