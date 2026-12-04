package school.cesar.bilhetepass.dominio.vendas.pedido;

import java.time.Clock;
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
import school.cesar.bilhetepass.dominio.Autorizacao;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.ICategoriaEspecialConsulta;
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
	public static final String CATEGORIA_NAO_AUTORIZADA_MODELO = "O comprador não possui autorização para a categoria %s";

	private final IPedidoRepositorio repositorio;
	private final IEventoConsulta eventoConsulta;
	private final ICategoriaEspecialConsulta categoriaEspecialConsulta;
	private final IOfertaFilaConsulta ofertaFilaConsulta;
	private final Clock relogio;

	public PedidoServico(ISegurancaServico segurancaServico, IPedidoRepositorio repositorio,
			IEventoConsulta eventoConsulta, ICategoriaEspecialConsulta categoriaEspecialConsulta,
			IOfertaFilaConsulta ofertaFilaConsulta, Clock relogio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);

		this.repositorio = Objects.requireNonNull(repositorio);
		this.eventoConsulta = Objects.requireNonNull(eventoConsulta);
		this.categoriaEspecialConsulta = Objects.requireNonNull(categoriaEspecialConsulta);
		this.ofertaFilaConsulta = Objects.requireNonNull(ofertaFilaConsulta);
		this.relogio = Objects.requireNonNull(relogio);
	}

	@Override
	public PedidoAutorizacoes criarAutorizacoes(Optional<PedidoIdentificador> identificador) {
		Objects.requireNonNull(identificador);

		var administrador = getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
		var usuario = getSegurancaServico().possuiAutorizacao(Autorizacao.USUARIO.name());
		var comprador = usuario && identificador.map(this::compradorDoPedido).orElse(true);
		return new PedidoAutorizacoes(false, comprador || administrador, false, false, usuario, comprador, comprador,
				comprador, comprador, administrador, administrador, administrador, administrador);
	}

	private boolean compradorDoPedido(PedidoIdentificador identificador) {
		if (!repositorio.existePorIdentificador(identificador)) {
			return true;
		}
		var comprador = getSegurancaServico().getUsuario();
		return repositorio.buscarPorIdentificador(identificador).getComprador().equals(comprador);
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

		var ingressos = new ArrayList<PedidoIngresso>();
		for (var selecao : selecoes) {
			selecao.getCategoria().ifPresent(categoria -> Validate.validState(
					categoriaEspecialConsulta.possuiAutorizacao(comprador, categoria),
					CATEGORIA_NAO_AUTORIZADA_MODELO, categoria));
			var lote = Objects.requireNonNull(lotes.get(selecao.getLote()));
			for (var i = 0; i < selecao.getQuantidade(); i++) {
				ingressos.add(PedidoIngresso.reservar(lote, selecao.getCategoria()));
			}
		}

		return repositorio.incluir(Pedido.reservar(comprador, eventos.getFirst(), ingressos, agora));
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
		validarExistencia(eventoConsulta::existeCupom, cupom, CUPOM_INEXISTENTE_MODELO);

		var cupomVenda = eventoConsulta.buscarCupom(cupom);
		return gravar(identificador, pedido -> pedido.aplicarCupom(cupomVenda, relogio.instant()));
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
