package school.cesar.bilhetepass.dominio.atendimento.chamado;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;
import school.cesar.bilhetepass.dominio.Dinheiro;

public final class Chamado implements IAgregado<ChamadoIdentificador> {
	public static final String JA_ENCERRADO_MODELO = "O chamado %s já está encerrado";
	public static final String JA_DECIDIDO_MODELO = "O chamado %s já foi decidido";
	public static final String NAO_E_REEMBOLSO_MODELO = "O chamado %s não é de reembolso";

	private final ChamadoIdentificador identificador;
	private final PedidoIdentificador pedido;
	private final EventoIdentificador evento;
	private final String comprador;
	private final String assunto;
	private final TipoChamado tipo;
	private final Optional<MotivoReembolso> motivo;
	private final SituacaoChamado situacao;
	private final List<Mensagem> mensagens;
	private final Optional<String> resolucao;
	private final Optional<DecisaoReembolso> decisao;
	private final Optional<Dinheiro> valorEstornado;
	private final Instant abertoEm;
	private final Optional<Instant> decididoEm;

	public Chamado(ChamadoIdentificador identificador, PedidoIdentificador pedido, EventoIdentificador evento,
			String comprador, String assunto, TipoChamado tipo, Optional<MotivoReembolso> motivo,
			Optional<SituacaoChamado> situacao, Optional<List<Mensagem>> mensagens,
			Optional<String> resolucao, Optional<DecisaoReembolso> decisao, Optional<Dinheiro> valorEstornado,
			Instant abertoEm, Optional<Instant> decididoEm) {
		this.identificador = Objects.requireNonNull(identificador);
		this.pedido = Objects.requireNonNull(pedido);
		this.evento = Objects.requireNonNull(evento);
		this.comprador = Validate.notBlank(comprador, "Comprador do chamado em branco");
		this.assunto = Validate.notBlank(assunto, "Assunto do chamado em branco");
		this.tipo = Objects.requireNonNull(tipo);
		this.motivo = Objects.requireNonNull(motivo);
		this.situacao = Objects.requireNonNull(situacao).orElse(SituacaoChamado.ABERTO);
		this.mensagens = List.copyOf(Objects.requireNonNull(mensagens).orElse(List.of()));
		this.resolucao = Objects.requireNonNull(resolucao);
		this.decisao = Objects.requireNonNull(decisao);
		this.valorEstornado = Objects.requireNonNull(valorEstornado);
		this.abertoEm = Objects.requireNonNull(abertoEm);
		this.decididoEm = Objects.requireNonNull(decididoEm);

		Validate.isTrue(decisao.isEmpty() || tipo == TipoChamado.REEMBOLSO,
				"Somente chamados de reembolso possuem decisão");
		Validate.isTrue(motivo.isEmpty() || tipo == TipoChamado.REEMBOLSO,
				"Somente chamados de reembolso possuem motivo");
		Validate.isTrue(tipo != TipoChamado.REEMBOLSO || motivo.isPresent(),
				"Um chamado de reembolso exige um motivo");
	}

	public Chamado responder(String autor, String texto, Instant agora) {
		Validate.validState(situacao != SituacaoChamado.ENCERRADO, JA_ENCERRADO_MODELO, identificador);

		var novas = new ArrayList<>(mensagens);
		novas.add(new Mensagem(new MensagemIdentificador(identificador + "-" + (novas.size() + 1)), autor, texto,
				agora));

		return copia(SituacaoChamado.RESPONDIDO, novas, resolucao, decisao, valorEstornado, decididoEm);
	}

	public Chamado encerrar(String resolucao) {
		Validate.validState(situacao != SituacaoChamado.ENCERRADO, JA_ENCERRADO_MODELO, identificador);

		return copia(SituacaoChamado.ENCERRADO, mensagens, Optional.of(resolucao), decisao, valorEstornado,
				decididoEm);
	}

	public Chamado aprovarReembolso(Dinheiro valor, Instant agora) {
		validarDecisaoPendente();

		return copia(SituacaoChamado.ENCERRADO, mensagens, resolucao, Optional.of(DecisaoReembolso.APROVADO),
				Optional.of(valor), Optional.of(agora));
	}

	public Chamado recusarReembolso(String justificativa, Instant agora) {
		validarDecisaoPendente();

		return copia(SituacaoChamado.ENCERRADO, mensagens, Optional.of(justificativa),
				Optional.of(DecisaoReembolso.RECUSADO), Optional.empty(), Optional.of(agora));
	}

	private void validarDecisaoPendente() {
		Validate.validState(tipo == TipoChamado.REEMBOLSO, NAO_E_REEMBOLSO_MODELO, identificador);
		Validate.validState(decisao.isEmpty(), JA_DECIDIDO_MODELO, identificador);
	}

	public boolean decidido() {
		return decisao.isPresent();
	}

	public boolean encerrado() {
		return situacao == SituacaoChamado.ENCERRADO;
	}

	private Chamado copia(SituacaoChamado situacao, List<Mensagem> mensagens, Optional<String> resolucao,
			Optional<DecisaoReembolso> decisao, Optional<Dinheiro> valorEstornado, Optional<Instant> decididoEm) {
		return new Chamado(identificador, pedido, evento, comprador, assunto, tipo, motivo, Optional.of(situacao),
				Optional.of(mensagens), resolucao, decisao, valorEstornado, abertoEm, decididoEm);
	}

	@Override
	public Optional<ChamadoIdentificador> getIdentificador() {
		return Optional.of(identificador);
	}

	public PedidoIdentificador getPedido() {
		return pedido;
	}

	public EventoIdentificador getEvento() {
		return evento;
	}

	public String getComprador() {
		return comprador;
	}

	public String getAssunto() {
		return assunto;
	}

	public Optional<MotivoReembolso> getMotivo() {
		return motivo;
	}

	public TipoChamado getTipo() {
		return tipo;
	}

	public SituacaoChamado getSituacao() {
		return situacao;
	}

	public List<Mensagem> getMensagens() {
		return mensagens;
	}

	public Optional<String> getResolucao() {
		return resolucao;
	}

	public Optional<DecisaoReembolso> getDecisao() {
		return decisao;
	}

	public Optional<Dinheiro> getValorEstornado() {
		return valorEstornado;
	}

	public Instant getAbertoEm() {
		return abertoEm;
	}

	public Optional<Instant> getDecididoEm() {
		return decididoEm;
	}
}
