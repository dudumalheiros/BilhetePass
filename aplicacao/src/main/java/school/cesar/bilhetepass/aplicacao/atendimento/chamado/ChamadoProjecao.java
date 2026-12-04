package school.cesar.bilhetepass.aplicacao.atendimento.chamado;

import java.time.Instant;
import java.util.Objects;

import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;
import school.cesar.bilhetepass.dominio.atendimento.chamado.Chamado;
import school.cesar.bilhetepass.dominio.atendimento.chamado.ChamadoIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.chamado.PedidoIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.chamado.SituacaoChamado;
import school.cesar.bilhetepass.dominio.atendimento.chamado.TipoChamado;

public final class ChamadoProjecao implements IProjecao<Chamado> {
	private final ChamadoIdentificador identificador;
	private final PedidoIdentificador pedido;
	private final String comprador;
	private final String assunto;
	private final TipoChamado tipo;
	private final SituacaoChamado situacao;
	private final Instant abertoEm;

	public ChamadoProjecao(ChamadoIdentificador identificador, PedidoIdentificador pedido, String comprador,
			String assunto, TipoChamado tipo, SituacaoChamado situacao, Instant abertoEm) {
		this.identificador = Objects.requireNonNull(identificador);
		this.pedido = Objects.requireNonNull(pedido);
		this.comprador = Objects.requireNonNull(comprador);
		this.assunto = Objects.requireNonNull(assunto);
		this.tipo = Objects.requireNonNull(tipo);
		this.situacao = Objects.requireNonNull(situacao);
		this.abertoEm = Objects.requireNonNull(abertoEm);
	}

	public ChamadoProjecao(String identificador, String pedido, String comprador, String assunto, TipoChamado tipo,
			SituacaoChamado situacao, Instant abertoEm) {
		this(new ChamadoIdentificador(identificador), new PedidoIdentificador(pedido), comprador, assunto, tipo,
				situacao, abertoEm);
	}

	public ChamadoIdentificador getIdentificador() {
		return identificador;
	}

	public PedidoIdentificador getPedido() {
		return pedido;
	}

	public String getComprador() {
		return comprador;
	}

	public String getAssunto() {
		return assunto;
	}

	public TipoChamado getTipo() {
		return tipo;
	}

	public SituacaoChamado getSituacao() {
		return situacao;
	}

	public Instant getAbertoEm() {
		return abertoEm;
	}
}
