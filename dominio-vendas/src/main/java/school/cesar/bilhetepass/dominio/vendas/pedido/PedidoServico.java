package school.cesar.bilhetepass.dominio.vendas.pedido;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import school.cesar.bilhetepass.dominio.Autorizacao;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.ICategoriaEspecialConsulta;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.IContatoUsuarioConsulta;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.IEquipeEntradaConsulta;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.IEventoConsulta;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.IOfertaFilaConsulta;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.IPedidoRepositorio;

public final class PedidoServico extends AgregadoServicoAbstrato<PedidoIdentificador, Pedido, PedidoAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe pedido com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe um pedido com o identificador %s";
	public static final String CUPOM_INEXISTENTE_MODELO = "Não existe o cupom %s";
	public static final String EVENTO_NAO_PUBLICADO_MODELO = "O evento %s não está publicado";
	public static final String EVENTO_CANCELADO_MODELO = "O evento %s está cancelado";
	public static final String LOTE_FORA_VIGENCIA_MODELO = "O lote %s não está vigente";
	public static final String LOTE_ESGOTADO_MODELO = "O lote %s está esgotado";
	public static final String LOTE_SALDO_INSUFICIENTE_MODELO = "O lote %s possui apenas %d unidades livres";
	public static final String EVENTOS_DIFERENTES = "Os lotes selecionados pertencem a eventos diferentes";
	public static final String INGRESSO_RESTRITO = "O ingresso só pode ser consultado pelo titular e pelo comprador";
	public static final String EQUIPE_DO_EVENTO = "Somente a equipe de entrada do evento pode validar ingressos";
	public static final String REVERSAO_SEM_CONFIRMACAO = "A reversão exige confirmação";
	public static final String CATEGORIA_NAO_AUTORIZADA_MODELO = "O comprador não possui autorização para a categoria %s";
	public static final String CATEGORIA_UM_INGRESSO_MODELO = "A autorização para a categoria %s vale para um único ingresso";
	public static final String CATEGORIA_JA_UTILIZADA_MODELO = "A autorização para a categoria %s neste evento já foi usada em outra reserva";

	private final IPedidoRepositorio repositorio;
	private final IEventoConsulta eventoConsulta;
	private final ICategoriaEspecialConsulta categoriaEspecialConsulta;
	private final IOfertaFilaConsulta ofertaFilaConsulta;
	private final IEquipeEntradaConsulta equipeEntradaConsulta;
	private final IContatoUsuarioConsulta contatoUsuarioConsulta;
	private final Clock relogio;

	public PedidoServico(ISegurancaServico segurancaServico, IPedidoRepositorio repositorio,
			IEventoConsulta eventoConsulta, ICategoriaEspecialConsulta categoriaEspecialConsulta,
			IOfertaFilaConsulta ofertaFilaConsulta, IEquipeEntradaConsulta equipeEntradaConsulta,
			IContatoUsuarioConsulta contatoUsuarioConsulta, Clock relogio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);

		this.repositorio = Objects.requireNonNull(repositorio);
		this.eventoConsulta = Objects.requireNonNull(eventoConsulta);
		this.categoriaEspecialConsulta = Objects.requireNonNull(categoriaEspecialConsulta);
		this.ofertaFilaConsulta = Objects.requireNonNull(ofertaFilaConsulta);
		this.equipeEntradaConsulta = Objects.requireNonNull(equipeEntradaConsulta);
		this.contatoUsuarioConsulta = Objects.requireNonNull(contatoUsuarioConsulta);
		this.relogio = Objects.requireNonNull(relogio);
	}

	@Override
	public PedidoAutorizacoes criarAutorizacoes(Optional<PedidoIdentificador> identificador) {
		Objects.requireNonNull(identificador);

		var administrador = getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
		var usuario = getSegurancaServico().possuiAutorizacao(Autorizacao.USUARIO.name());
		var pedido = identificador.filter(repositorio::existePorIdentificador)
				.map(repositorio::buscarPorIdentificador);
		var comprador = usuario && pedido.map(this::compradorDoPedido).orElse(true);
		var titular = usuario && pedido.map(this::titularDoPedido).orElse(true);
		var equipe = pedido.map(this::equipeDoEvento).orElseGet(this::equipeDeAlgumEvento);
		return new PedidoAutorizacoes(false, comprador || administrador, false, false, usuario && !administrador, comprador, comprador,
				comprador, comprador, administrador, administrador, administrador, administrador,
				comprador || titular, comprador, comprador, comprador, equipe, equipe);
	}

	private boolean compradorDoPedido(Pedido pedido) {
		return pedido.getComprador().equals(getSegurancaServico().getUsuario());
	}

	private boolean titularDoPedido(Pedido pedido) {
		return pedido.getIngressos().stream().anyMatch(this::ehTitular);
	}

	private boolean ehTitular(PedidoIngresso ingresso) {
		var email = contatoUsuarioConsulta.buscarEmail(getSegurancaServico().getUsuario());
		return email.isPresent() && ingresso.getTitular().map(Titular::getContato).filter(email.get()::equals).isPresent();
	}

	private boolean equipeDoEvento(Pedido pedido) {
		return equipeEntradaConsulta.integraEquipe(getSegurancaServico().getUsuario(), pedido.getEvento());
	}

	private boolean equipeDeAlgumEvento() {
		return equipeEntradaConsulta.integraAlgumaEquipe(getSegurancaServico().getUsuario());
	}

	public Pedido reservar(List<SelecaoIngresso> selecoes) {
		Objects.requireNonNull(selecoes);
		Validate.notEmpty(selecoes, "A seleção de ingressos está vazia");

		validarAutorizacao(Optional.empty(), PedidoAutorizacoes::getReservar);

		var agora = relogio.instant();
		var comprador = getSegurancaServico().getUsuario();

		var lotes = new LinkedHashMap<LoteIdentificador, LoteVenda>();
		var quantidades = new LinkedHashMap<LoteIdentificador, Integer>();
		for (var selecao : selecoes) {
			lotes.computeIfAbsent(selecao.getLote(), eventoConsulta::buscarLote);
			quantidades.merge(selecao.getLote(), selecao.getQuantidade(), Integer::sum);
		}

		var eventos = lotes.values().stream().map(LoteVenda::getEvento).distinct().toList();
		Validate.isTrue(eventos.size() == 1, EVENTOS_DIFERENTES);
		validarEventoPublicado(eventos.getFirst());

		for (var lote : lotes.values()) {
			Validate.validState(lote.isVigente(agora), LOTE_FORA_VIGENCIA_MODELO, lote.getIdentificador());

			var livres = lote.livres(repositorio.contarUnidadesComprometidas(lote.getIdentificador()),
					ofertaFilaConsulta.contarUnidadesOfertadas(lote.getIdentificador()));
			var solicitadas = Objects.requireNonNull(quantidades.get(lote.getIdentificador()));
			Validate.validState(livres > 0, LOTE_ESGOTADO_MODELO, lote.getIdentificador());
			Validate.validState(solicitadas <= livres, LOTE_SALDO_INSUFICIENTE_MODELO, lote.getIdentificador(),
					livres);
		}

		validarCategorias(selecoes, comprador, eventos.getFirst(), agora);

		var ingressos = new ArrayList<PedidoIngresso>();
		for (var selecao : selecoes) {
			var lote = Objects.requireNonNull(lotes.get(selecao.getLote()));
			for (var i = 0; i < selecao.getQuantidade(); i++) {
				ingressos.add(PedidoIngresso.reservar(lote, selecao.getCategoria()));
			}
		}

		return repositorio.incluir(Pedido.reservar(comprador, eventos.getFirst(), ingressos, agora));
	}

	/** Cada autorização de categoria especial permite reservar um único ingresso no evento. */
	private void validarCategorias(List<SelecaoIngresso> selecoes, String comprador, EventoIdentificador evento,
			Instant agora) {
		var quantidades = new LinkedHashMap<String, Integer>();
		for (var selecao : selecoes) {
			selecao.getCategoria().ifPresent(categoria -> quantidades.merge(categoria, selecao.getQuantidade(), Integer::sum));
		}
		quantidades.forEach((categoria, quantidade) -> {
			Validate.validState(categoriaEspecialConsulta.possuiAutorizacao(comprador, categoria, evento, agora),
					CATEGORIA_NAO_AUTORIZADA_MODELO, categoria);
			Validate.validState(quantidade == 1, CATEGORIA_UM_INGRESSO_MODELO, categoria);
			Validate.validState(repositorio.contarIngressosDaCategoria(comprador, evento, categoria) == 0,
					CATEGORIA_JA_UTILIZADA_MODELO, categoria);
		});
	}

	private void validarEventoPublicado(EventoIdentificador evento) {
		switch (eventoConsulta.buscarSituacao(evento)) {
		case RASCUNHO -> throw new IllegalStateException(String.format(EVENTO_NAO_PUBLICADO_MODELO, evento));
		case CANCELADO -> throw new IllegalStateException(String.format(EVENTO_CANCELADO_MODELO, evento));
		case PUBLICADO -> {
		}
		}
	}

	public Pedido informarTitular(PedidoIdentificador identificador, int ingresso, Titular titular) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(titular);

		return executar(identificador, PedidoAutorizacoes::getInformarTitular,
				pedido -> pedido.informarTitular(ingresso, titular));
	}

	public Pedido aplicarCupom(PedidoIdentificador identificador, CupomCodigo cupom) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(cupom);

		validarAutorizacao(Optional.of(identificador), PedidoAutorizacoes::getAplicarCupom);
		validarExistencia(identificador);
		var pedido = repositorio.buscarPorIdentificador(identificador);
		validarExistencia(c -> eventoConsulta.existeCupom(c, pedido.getEvento()), cupom, CUPOM_INEXISTENTE_MODELO);

		var cupomVenda = eventoConsulta.buscarCupom(cupom, pedido.getEvento());
		var atualizado = pedido.aplicarCupom(cupomVenda, relogio.instant());
		repositorio.alterar(atualizado);
		return atualizado;
	}

	public Pedido pagarComCartao(PedidoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return executar(identificador, PedidoAutorizacoes::getPagarComCartao,
				pedido -> pedido.pagarComCartao(relogio.instant()));
	}

	public Pedido recusarPagamento(PedidoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return executar(identificador, PedidoAutorizacoes::getRecusarPagamento, Pedido::recusarPagamento);
	}

	public Pedido aprovarPagamento(PedidoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return executar(identificador, PedidoAutorizacoes::getAprovarPagamento,
				pedido -> pedido.aprovarPagamento(relogio.instant()));
	}

	public Pedido gerarCobrancaPix(PedidoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return executar(identificador, PedidoAutorizacoes::getGerarCobrancaPix,
				pedido -> pedido.gerarCobrancaPix(relogio.instant()));
	}

	public Pedido confirmarPix(PedidoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return executar(identificador, PedidoAutorizacoes::getConfirmarPix,
				pedido -> pedido.confirmarPix(relogio.instant()));
	}

	public Pedido expirar(PedidoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return executar(identificador, PedidoAutorizacoes::getExpirar, pedido -> pedido.expirar(relogio.instant()));
	}

	/**
	 * Consulta um ingresso emitido, com seu código de validação. Somente o titular
	 * do ingresso e o comprador do pedido têm acesso.
	 */
	public PedidoIngresso consultarIngresso(PedidoIdentificador identificador, int ingresso) {
		Objects.requireNonNull(identificador);

		validarAutorizacao(Optional.of(identificador), PedidoAutorizacoes::getConsultarIngresso);
		validarExistencia(identificador);

		var pedido = repositorio.buscarPorIdentificador(identificador);
		Validate.isTrue(ingresso >= 1 && ingresso <= pedido.getIngressos().size(), Pedido.INGRESSO_INEXISTENTE_MODELO,
				ingresso);
		var encontrado = pedido.getIngressos().get(ingresso - 1);
		if (!compradorDoPedido(pedido) && !ehTitular(encontrado)) {
			throw new NaoAutorizadoExcecao(INGRESSO_RESTRITO);
		}
		return encontrado;
	}

	public Pedido corrigirNomeDoTitular(PedidoIdentificador identificador, int ingresso, String nome) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(nome);

		return executar(identificador, PedidoAutorizacoes::getCorrigirTitular,
				pedido -> pedido.corrigirNomeDoTitular(ingresso, nome, periodoDe(pedido), relogio.instant()));
	}

	public Pedido transferirIngresso(PedidoIdentificador identificador, int ingresso, Titular novoTitular) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(novoTitular);

		return executar(identificador, PedidoAutorizacoes::getTransferirIngresso,
				pedido -> pedido.transferirIngresso(ingresso, novoTitular, periodoDe(pedido), relogio.instant()));
	}

	public Pedido cancelarIngresso(PedidoIdentificador identificador, int ingresso) {
		Objects.requireNonNull(identificador);

		return executar(identificador, PedidoAutorizacoes::getCancelarIngresso,
				pedido -> pedido.cancelarIngresso(ingresso, periodoDe(pedido), relogio.instant()));
	}

	/**
	 * Registra o check-in do ingresso identificado pelo código lido na portaria.
	 * Somente a equipe de entrada do evento pode registrá-lo.
	 */
	public LeituraIngresso registrarCheckin(CodigoValidacao codigo) {
		Objects.requireNonNull(codigo);

		validarAutorizacao(Optional.empty(), PedidoAutorizacoes::getRegistrarCheckin);
		var pedido = buscarPorCodigoComoEquipe(codigo);
		var numero = pedido.buscarNumeroPorCodigo(codigo).orElseThrow();
		var agora = relogio.instant();

		var alterado = pedido.registrarCheckin(codigo, getSegurancaServico().getUsuario(), periodoDe(pedido), agora);
		repositorio.alterar(alterado);

		var ingresso = alterado.getIngressos().get(numero - 1);
		return new LeituraIngresso(alterado.getIdentificador().orElseThrow(), numero,
				ingresso.getTitular().orElseThrow(), ingresso.getLote(), agora);
	}

	/**
	 * Reverte um check-in registrado por engano. A reversão exige confirmação e
	 * preserva o registro revertido no histórico.
	 */
	public Pedido reverterCheckin(CodigoValidacao codigo, boolean confirmado) {
		Objects.requireNonNull(codigo);

		validarAutorizacao(Optional.empty(), PedidoAutorizacoes::getReverterCheckin);
		var pedido = buscarPorCodigoComoEquipe(codigo);
		Validate.isTrue(confirmado, REVERSAO_SEM_CONFIRMACAO);

		var alterado = pedido.reverterCheckin(codigo, getSegurancaServico().getUsuario(), relogio.instant());
		repositorio.alterar(alterado);
		return alterado;
	}

	private Pedido buscarPorCodigoComoEquipe(CodigoValidacao codigo) {
		var pedido = repositorio.buscarPorCodigoValidacao(codigo)
				.orElseThrow(() -> new IllegalStateException(Pedido.CODIGO_INEXISTENTE));
		if (!equipeDoEvento(pedido)) {
			throw new NaoAutorizadoExcecao(EQUIPE_DO_EVENTO);
		}
		return pedido;
	}

	private PeriodoEvento periodoDe(Pedido pedido) {
		return eventoConsulta.buscarPeriodo(pedido.getEvento());
	}

	private Pedido executar(PedidoIdentificador identificador,
			Predicate<PedidoAutorizacoes> autorizacao,
			UnaryOperator<Pedido> acao) {
		validarAutorizacao(Optional.of(identificador), autorizacao);
		validarExistencia(identificador);

		return gravar(identificador, acao);
	}

	private Pedido gravar(PedidoIdentificador identificador, UnaryOperator<Pedido> acao) {
		var pedido = repositorio.buscarPorIdentificador(identificador);
		var alterado = acao.apply(pedido);
		if (alterado != pedido) {
			repositorio.alterar(alterado);
		}
		return alterado;
	}
}
