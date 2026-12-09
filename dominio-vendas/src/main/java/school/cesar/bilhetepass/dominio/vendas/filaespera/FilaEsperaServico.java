package school.cesar.bilhetepass.dominio.vendas.filaespera;

import java.time.Clock;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import school.cesar.bilhetepass.dominio.Autorizacao;
import school.cesar.bilhetepass.dominio.vendas.filaespera.spi.IFilaEsperaRepositorio;
import school.cesar.bilhetepass.dominio.vendas.pedido.LoteIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.LoteVenda;
import school.cesar.bilhetepass.dominio.vendas.pedido.Pedido;
import school.cesar.bilhetepass.dominio.vendas.pedido.PedidoServico;
import school.cesar.bilhetepass.dominio.vendas.pedido.SelecaoIngresso;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.IEventoConsulta;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.IPedidoRepositorio;

public final class FilaEsperaServico
		extends AgregadoServicoAbstrato<FilaEsperaIdentificador, FilaEspera, FilaEsperaAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe entrada na fila de espera com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe uma entrada na fila de espera com o identificador %s";
	public static final String LOTE_FORA_VIGENCIA_MODELO = "O lote %s não está vigente";
	public static final String LOTE_COM_UNIDADES_LIVRES_MODELO = "O lote %s possui unidades livres";
	public static final String JA_NA_FILA_MODELO = "O comprador já está na fila de espera do lote %s";

	private final IFilaEsperaRepositorio repositorio;
	private final IPedidoRepositorio pedidoRepositorio;
	private final IEventoConsulta eventoConsulta;
	private final PedidoServico pedidoServico;
	private final Clock relogio;

	public FilaEsperaServico(ISegurancaServico segurancaServico, IFilaEsperaRepositorio repositorio,
			IPedidoRepositorio pedidoRepositorio, IEventoConsulta eventoConsulta, PedidoServico pedidoServico,
			Clock relogio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);

		this.repositorio = Objects.requireNonNull(repositorio);
		this.pedidoRepositorio = Objects.requireNonNull(pedidoRepositorio);
		this.eventoConsulta = Objects.requireNonNull(eventoConsulta);
		this.pedidoServico = Objects.requireNonNull(pedidoServico);
		this.relogio = Objects.requireNonNull(relogio);
	}

	@Override
	public FilaEsperaAutorizacoes criarAutorizacoes(Optional<FilaEsperaIdentificador> identificador) {
		Objects.requireNonNull(identificador);

		var administrador = getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
		var usuario = getSegurancaServico().possuiAutorizacao(Autorizacao.USUARIO.name());
		var comprador = usuario && identificador.map(this::compradorDaEntrada).orElse(true);
		return new FilaEsperaAutorizacoes(false, comprador || administrador, false, false, usuario, comprador,
				comprador, comprador, administrador, administrador);
	}

	private boolean compradorDaEntrada(FilaEsperaIdentificador identificador) {
		if (!repositorio.existePorIdentificador(identificador)) {
			return true;
		}
		var comprador = getSegurancaServico().getUsuario();
		return repositorio.buscarPorIdentificador(identificador).getComprador().equals(comprador);
	}

	public FilaEspera entrar(LoteIdentificador lote) {
		Objects.requireNonNull(lote);

		validarAutorizacao(Optional.empty(), FilaEsperaAutorizacoes::getEntrar);

		var agora = relogio.instant();
		var comprador = getSegurancaServico().getUsuario();
		var loteVenda = eventoConsulta.buscarLote(lote);
		Validate.validState(loteVenda.isVigente(agora), LOTE_FORA_VIGENCIA_MODELO, lote);
		Validate.validState(livres(loteVenda) == 0, LOTE_COM_UNIDADES_LIVRES_MODELO, lote);
		Validate.validState(!repositorio.existeAtivaPorCompradorELote(comprador, lote), JA_NA_FILA_MODELO, lote);

		return repositorio.incluir(FilaEspera.entrar(comprador, lote, agora));
	}

	public int posicao(FilaEsperaIdentificador identificador) {
		Objects.requireNonNull(identificador);

		validarAutorizacao(Optional.of(identificador), FilaEsperaAutorizacoes::getBuscar);
		validarExistencia(identificador);

		return repositorio.contarAtivasAnteriores(repositorio.buscarPorIdentificador(identificador)) + 1;
	}

	public void ofertarVaga(LoteIdentificador lote) {
		Objects.requireNonNull(lote);

		validarAutorizacao(Optional.empty(), FilaEsperaAutorizacoes::getOfertarVaga);

		passarVaga(lote);
	}

	public Pedido aceitarOferta(FilaEsperaIdentificador identificador) {
		Objects.requireNonNull(identificador);

		validarAutorizacao(Optional.of(identificador), FilaEsperaAutorizacoes::getAceitarOferta);
		validarExistencia(identificador);

		var entrada = repositorio.buscarPorIdentificador(identificador);
		repositorio.alterar(entrada.aceitar(relogio.instant()));

		return pedidoServico.reservar(List.of(new SelecaoIngresso(entrada.getLote(), 1, Optional.empty())));
	}

	public FilaEspera recusarOferta(FilaEsperaIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return encerrar(identificador, FilaEsperaAutorizacoes::getRecusarOferta, entrada -> entrada.recusar());
	}

	public FilaEspera sairDaFila(FilaEsperaIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return encerrar(identificador, FilaEsperaAutorizacoes::getSairDaFila, entrada -> entrada.sair());
	}

	public FilaEspera expirarOferta(FilaEsperaIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return encerrar(identificador, FilaEsperaAutorizacoes::getExpirarOferta,
				entrada -> entrada.expirarOferta(relogio.instant()));
	}

	private FilaEspera encerrar(FilaEsperaIdentificador identificador, Predicate<FilaEsperaAutorizacoes> autorizacao,
			UnaryOperator<FilaEspera> acao) {
		validarAutorizacao(Optional.of(identificador), autorizacao);
		validarExistencia(identificador);

		var entrada = repositorio.buscarPorIdentificador(identificador);
		var encerrada = acao.apply(entrada);
		if (encerrada != entrada) {
			repositorio.alterar(encerrada);
			passarVaga(entrada.getLote());
		}
		return encerrada;
	}

	private void passarVaga(LoteIdentificador lote) {
		if (!repositorio.existeAguardandoPorLote(lote) || livres(eventoConsulta.buscarLote(lote)) == 0) {
			return;
		}
		var proxima = repositorio.buscarPrimeiraAguardandoPorLote(lote);
		repositorio.alterar(proxima.ofertar(relogio.instant()));
	}

	private int livres(LoteVenda lote) {
		return lote.livres(pedidoRepositorio.contarUnidadesComprometidas(lote.getIdentificador()),
				repositorio.contarOfertasAtivasPorLote(lote.getIdentificador()));
	}
}
