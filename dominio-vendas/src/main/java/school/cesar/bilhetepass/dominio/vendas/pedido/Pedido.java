package school.cesar.bilhetepass.dominio.vendas.pedido;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;

public final class Pedido implements IAgregado<PedidoIdentificador> {
	public static final Duration RESERVA_PRAZO = Duration.ofMinutes(15);

	public static final String RESERVA_VENCIDA = "A reserva do pedido está vencida";
	public static final String RESERVA_VIGENTE = "A reserva do pedido ainda está vigente";
	public static final String NAO_AGUARDA_PAGAMENTO = "O pedido não está aguardando pagamento";
	public static final String NAO_AGUARDA_APROVACAO = "O pedido não está aguardando aprovação";
	public static final String JA_PAGO = "O pedido já foi pago";
	public static final String SEM_COBRANCA_PIX = "Não existe cobrança PIX gerada para o pedido";
	public static final String INGRESSO_INEXISTENTE_MODELO = "O pedido não possui o ingresso %d";
	public static final String TITULAR_AUSENTE_MODELO = "O ingresso %d não possui titular";
	public static final String CUPOM_EXISTENTE = "O pedido já possui um cupom";
	public static final String CUPOM_INATIVO_MODELO = "O cupom %s não está ativo";
	public static final String CUPOM_FORA_VALIDADE_MODELO = "O cupom %s está fora da validade";
	public static final String CUPOM_SEM_USOS_MODELO = "O cupom %s não possui usos disponíveis";

	private final Optional<PedidoIdentificador> identificador;
	private final String comprador;
	private final EventoIdentificador evento;
	private final List<PedidoIngresso> ingressos;
	private final Optional<CupomCodigo> cupom;
	private final Dinheiro desconto;
	private final Instant criadoEm;
	private final SituacaoPedido situacao;
	private final Optional<FormaPagamento> formaPagamento;
	private final boolean cobrancaPixGerada;

	public Pedido(Optional<PedidoIdentificador> identificador, String comprador, EventoIdentificador evento,
			List<PedidoIngresso> ingressos, Optional<CupomCodigo> cupom, Dinheiro desconto, Instant criadoEm,
			SituacaoPedido situacao, Optional<FormaPagamento> formaPagamento, boolean cobrancaPixGerada) {
		this.identificador = Objects.requireNonNull(identificador);
		this.comprador = Validate.notBlank(comprador, "Comprador do pedido em branco");
		this.evento = Objects.requireNonNull(evento);
		this.ingressos = List.copyOf(Validate.notEmpty(ingressos, "O pedido deve possuir ao menos um ingresso"));
		this.cupom = Objects.requireNonNull(cupom);
		this.desconto = Objects.requireNonNull(desconto);
		this.criadoEm = Objects.requireNonNull(criadoEm);
		this.situacao = Objects.requireNonNull(situacao);
		this.formaPagamento = Objects.requireNonNull(formaPagamento);
		this.cobrancaPixGerada = cobrancaPixGerada;
	}

	public static Pedido reservar(String comprador, EventoIdentificador evento, List<PedidoIngresso> ingressos,
			Instant agora) {
		return new Pedido(Optional.empty(), comprador, evento, ingressos, Optional.empty(), Dinheiro.ZERO, agora,
				SituacaoPedido.AGUARDANDO_PAGAMENTO, Optional.empty(), false);
	}

	public Pedido comIdentificador(PedidoIdentificador novoIdentificador) {
		Objects.requireNonNull(novoIdentificador);

		return copiar(Optional.of(novoIdentificador), ingressos, cupom, desconto, situacao, formaPagamento,
				cobrancaPixGerada);
	}

	public Instant getVencimento() {
		return criadoEm.plus(RESERVA_PRAZO);
	}

	public boolean isVigente(Instant agora) {
		Objects.requireNonNull(agora);

		return agora.isBefore(getVencimento());
	}

	public Dinheiro getSubtotal() {
		return ingressos.stream().map(PedidoIngresso::getPreco).reduce(Dinheiro.ZERO, Dinheiro::somar);
	}

	public Dinheiro getTotal() {
		return getSubtotal().subtrairLimitadoAZero(desconto);
	}

	public int getUnidadesComprometidas(LoteIdentificador lote) {
		Objects.requireNonNull(lote);

		if (situacao == SituacaoPedido.EXPIRADO) {
			return 0;
		}
		return (int) ingressos.stream().filter(ingresso -> ingresso.getLote().equals(lote)).count();
	}

	public Pedido informarTitular(int numeroIngresso, Titular titular) {
		Objects.requireNonNull(titular);
		Validate.isTrue(numeroIngresso >= 1 && numeroIngresso <= ingressos.size(), INGRESSO_INEXISTENTE_MODELO,
				numeroIngresso);
		Validate.validState(situacao == SituacaoPedido.AGUARDANDO_PAGAMENTO, NAO_AGUARDA_PAGAMENTO);

		var alterados = new ArrayList<>(ingressos);
		alterados.set(numeroIngresso - 1, ingressos.get(numeroIngresso - 1).comTitular(titular));
		return copiar(identificador, alterados, cupom, desconto, situacao, formaPagamento, cobrancaPixGerada);
	}

	public Pedido aplicarCupom(CupomVenda cupomVenda, Instant agora) {
		Objects.requireNonNull(cupomVenda);
		Objects.requireNonNull(agora);
		Validate.validState(situacao == SituacaoPedido.AGUARDANDO_PAGAMENTO, NAO_AGUARDA_PAGAMENTO);
		Validate.validState(cupom.isEmpty(), CUPOM_EXISTENTE);
		Validate.validState(cupomVenda.isAtivo(), CUPOM_INATIVO_MODELO, cupomVenda.getCodigo());
		Validate.validState(cupomVenda.isVigente(agora), CUPOM_FORA_VALIDADE_MODELO, cupomVenda.getCodigo());
		Validate.validState(cupomVenda.getUsosDisponiveis() > 0, CUPOM_SEM_USOS_MODELO, cupomVenda.getCodigo());

		return copiar(identificador, ingressos, Optional.of(cupomVenda.getCodigo()),
				cupomVenda.descontoSobre(getSubtotal()), situacao, formaPagamento, cobrancaPixGerada);
	}

	public Pedido pagarComCartao(Instant agora) {
		validarPagamento(agora);

		return copiar(identificador, ingressos, cupom, desconto, SituacaoPedido.AGUARDANDO_APROVACAO,
				Optional.of(FormaPagamento.CARTAO), false);
	}

	public Pedido recusarPagamento() {
		Validate.validState(situacao == SituacaoPedido.AGUARDANDO_APROVACAO, NAO_AGUARDA_APROVACAO);

		return copiar(identificador, ingressos, cupom, desconto, SituacaoPedido.AGUARDANDO_PAGAMENTO,
				Optional.empty(), false);
	}

	public Pedido gerarCobrancaPix(Instant agora) {
		validarPagamento(agora);

		return copiar(identificador, ingressos, cupom, desconto, SituacaoPedido.AGUARDANDO_PAGAMENTO,
				Optional.of(FormaPagamento.PIX), true);
	}

	public Pedido confirmarPix(Instant agora) {
		Objects.requireNonNull(agora);

		if (situacao == SituacaoPedido.APROVADO) {
			return this;
		}
		Validate.validState(situacao == SituacaoPedido.AGUARDANDO_PAGAMENTO && cobrancaPixGerada, SEM_COBRANCA_PIX);
		return aprovar(agora);
	}

	public Pedido aprovarPagamento(Instant agora) {
		Objects.requireNonNull(agora);

		if (situacao == SituacaoPedido.APROVADO) {
			return this;
		}
		Validate.validState(situacao == SituacaoPedido.AGUARDANDO_APROVACAO, NAO_AGUARDA_APROVACAO);
		return aprovar(agora);
	}

	public Pedido expirar(Instant agora) {
		Objects.requireNonNull(agora);

		if (situacao == SituacaoPedido.EXPIRADO) {
			return this;
		}
		Validate.validState(situacao != SituacaoPedido.APROVADO, JA_PAGO);
		Validate.validState(!isVigente(agora), RESERVA_VIGENTE);

		return copiar(identificador, ingressos, cupom, desconto, SituacaoPedido.EXPIRADO, formaPagamento,
				cobrancaPixGerada);
	}

	private Pedido aprovar(Instant agora) {
		Validate.validState(isVigente(agora), RESERVA_VENCIDA);

		var emitidos = ingressos.stream().map(PedidoIngresso::emitir).toList();
		return copiar(identificador, emitidos, cupom, desconto, SituacaoPedido.APROVADO, formaPagamento,
				cobrancaPixGerada);
	}

	private void validarPagamento(Instant agora) {
		Objects.requireNonNull(agora);
		Validate.validState(situacao == SituacaoPedido.AGUARDANDO_PAGAMENTO, NAO_AGUARDA_PAGAMENTO);
		Validate.validState(isVigente(agora), RESERVA_VENCIDA);
		for (var i = 0; i < ingressos.size(); i++) {
			Validate.validState(ingressos.get(i).getTitular().isPresent(), TITULAR_AUSENTE_MODELO, i + 1);
		}
	}

	private Pedido copiar(Optional<PedidoIdentificador> novoIdentificador, List<PedidoIngresso> novosIngressos,
			Optional<CupomCodigo> novoCupom, Dinheiro novoDesconto, SituacaoPedido novaSituacao,
			Optional<FormaPagamento> novaFormaPagamento, boolean novaCobrancaPixGerada) {
		return new Pedido(novoIdentificador, comprador, evento, novosIngressos, novoCupom, novoDesconto, criadoEm,
				novaSituacao, novaFormaPagamento, novaCobrancaPixGerada);
	}

	@Override
	public Optional<PedidoIdentificador> getIdentificador() {
		return identificador;
	}

	public String getComprador() {
		return comprador;
	}

	public EventoIdentificador getEvento() {
		return evento;
	}

	public List<PedidoIngresso> getIngressos() {
		return ingressos;
	}

	public Optional<CupomCodigo> getCupom() {
		return cupom;
	}

	public Dinheiro getDesconto() {
		return desconto;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

	public SituacaoPedido getSituacao() {
		return situacao;
	}

	public Optional<FormaPagamento> getFormaPagamento() {
		return formaPagamento;
	}

	public boolean isCobrancaPixGerada() {
		return cobrancaPixGerada;
	}
}
