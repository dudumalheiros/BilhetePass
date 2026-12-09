package school.cesar.bilhetepass.dominio.vendas.pedido;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.UnaryOperator;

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
	public static final String NAO_APROVADO = "O pedido não está aprovado";
	public static final String INGRESSO_INVALIDO_MODELO = "O ingresso %d não está válido";
	public static final String INGRESSO_INTRANSFERIVEL_MODELO = "O ingresso %d não pode ser transferido";
	public static final String EVENTO_JA_COMECOU = "O evento já começou";
	public static final String CODIGO_INEXISTENTE = "O código de validação não existe";
	public static final String CODIGO_SUBSTITUIDO = "O código foi substituído por uma transferência";
	public static final String INGRESSO_CANCELADO = "O ingresso foi cancelado";
	public static final String INGRESSO_INVALIDADO = "O ingresso foi invalidado";
	public static final String INGRESSO_UTILIZADO_MODELO = "O ingresso já foi utilizado às %s";
	public static final String PORTARIA_FECHADA_MODELO = "A portaria abre às %s";
	public static final String PORTARIA_ENCERRADA = "A portaria já foi encerrada";
	public static final String INGRESSO_NAO_UTILIZADO_MODELO = "O ingresso %d não está utilizado";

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
		return (int) ingressos.stream()
				.filter(ingresso -> ingresso.getLote().equals(lote) && ingresso.isComprometido()).count();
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

	/**
	 * Corrige o nome do titular de um ingresso válido, por exemplo, um erro de
	 * digitação. O e-mail e o código de validação são preservados; para trocar a
	 * pessoa é preciso transferir o ingresso.
	 */
	public Pedido corrigirNomeDoTitular(int numeroIngresso, String novoNome, PeriodoEvento periodo, Instant agora) {
		Validate.notBlank(novoNome, "Nome do titular em branco");
		validarGerenciavel(numeroIngresso, periodo, agora);

		return alterarIngresso(numeroIngresso, ingresso -> {
			var contato = ingresso.getTitular().orElseThrow(() -> new IllegalStateException("O ingresso não possui titular"))
					.getContato();
			return ingresso.comTitular(new Titular(novoNome, contato));
		});
	}

	/**
	 * Passa um ingresso válido e comum a um novo titular, substituindo o código de
	 * validação.
	 */
	public Pedido transferirIngresso(int numeroIngresso, Titular novoTitular, PeriodoEvento periodo, Instant agora) {
		Objects.requireNonNull(novoTitular);
		validarGerenciavel(numeroIngresso, periodo, agora);
		Validate.validState(ingressos.get(numeroIngresso - 1).isTransferivel(), INGRESSO_INTRANSFERIVEL_MODELO,
				numeroIngresso);

		return alterarIngresso(numeroIngresso, ingresso -> ingresso.transferir(novoTitular));
	}

	/**
	 * Cancela um ingresso válido, devolvendo sua unidade ao lote, sem estorno e sem
	 * alterar os demais ingressos do pedido.
	 */
	public Pedido cancelarIngresso(int numeroIngresso, PeriodoEvento periodo, Instant agora) {
		validarGerenciavel(numeroIngresso, periodo, agora);

		return alterarIngresso(numeroIngresso, PedidoIngresso::cancelar);
	}

	/** Localiza o ingresso pelo código atual ou por um código substituído em transferência. */
	public Optional<Integer> buscarNumeroPorCodigo(CodigoValidacao codigo) {
		Objects.requireNonNull(codigo);

		for (var i = 0; i < ingressos.size(); i++) {
			var ingresso = ingressos.get(i);
			if (ingresso.possuiCodigoAtual(codigo) || ingresso.possuiCodigoSubstituido(codigo)) {
				return Optional.of(i + 1);
			}
		}
		return Optional.empty();
	}

	/**
	 * Registra a entrada do ingresso na portaria. A leitura é negada, informando o
	 * motivo, se o código foi substituído, se o ingresso foi cancelado, invalidado
	 * ou já utilizado ou se a portaria está fechada.
	 */
	public Pedido registrarCheckin(CodigoValidacao codigo, String operador, PeriodoEvento periodo, Instant agora) {
		Objects.requireNonNull(codigo);
		Objects.requireNonNull(periodo);
		Objects.requireNonNull(agora);

		var numero = buscarNumeroPorCodigo(codigo)
				.orElseThrow(() -> new IllegalStateException(CODIGO_INEXISTENTE));
		var ingresso = ingressos.get(numero - 1);

		Validate.validState(ingresso.possuiCodigoAtual(codigo), CODIGO_SUBSTITUIDO);
		switch (ingresso.getSituacao()) {
		case CANCELADO -> throw new IllegalStateException(INGRESSO_CANCELADO);
		case INVALIDADO -> throw new IllegalStateException(INGRESSO_INVALIDADO);
		case UTILIZADO -> throw new IllegalStateException(String.format(INGRESSO_UTILIZADO_MODELO,
				periodo.formatarHorario(ingresso.getCheckinAtivo().orElseThrow().getRegistradoEm())));
		case VALIDO -> {
		}
		}
		Validate.validState(!agora.isBefore(periodo.getAberturaPortaria()), PORTARIA_FECHADA_MODELO,
				periodo.formatarHorario(periodo.getAberturaPortaria()));
		Validate.validState(!agora.isAfter(periodo.getTermino()), PORTARIA_ENCERRADA);

		return alterarIngresso(numero, atual -> atual.utilizar(agora, operador));
	}

	/** Reverte o check-in do ingresso, devolvendo-o ao estado válido sem apagar o registro. */
	public Pedido reverterCheckin(CodigoValidacao codigo, String operador, Instant agora) {
		Objects.requireNonNull(codigo);
		Objects.requireNonNull(agora);

		var numero = buscarNumeroPorCodigo(codigo)
				.orElseThrow(() -> new IllegalStateException(CODIGO_INEXISTENTE));
		Validate.validState(ingressos.get(numero - 1).getSituacao() == SituacaoIngresso.UTILIZADO,
				INGRESSO_NAO_UTILIZADO_MODELO, numero);

		return alterarIngresso(numero, ingresso -> ingresso.reverterUtilizacao(agora, operador));
	}

	private void validarGerenciavel(int numeroIngresso, PeriodoEvento periodo, Instant agora) {
		Objects.requireNonNull(periodo);
		Objects.requireNonNull(agora);
		Validate.isTrue(numeroIngresso >= 1 && numeroIngresso <= ingressos.size(), INGRESSO_INEXISTENTE_MODELO,
				numeroIngresso);
		Validate.validState(situacao == SituacaoPedido.APROVADO, NAO_APROVADO);
		Validate.validState(ingressos.get(numeroIngresso - 1).isValido(), INGRESSO_INVALIDO_MODELO, numeroIngresso);
		Validate.validState(!periodo.jaComecou(agora), EVENTO_JA_COMECOU);
	}

	private Pedido alterarIngresso(int numeroIngresso, UnaryOperator<PedidoIngresso> acao) {
		var alterados = new ArrayList<>(ingressos);
		alterados.set(numeroIngresso - 1, acao.apply(ingressos.get(numeroIngresso - 1)));
		return copiar(identificador, alterados, cupom, desconto, situacao, formaPagamento, cobrancaPixGerada);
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
