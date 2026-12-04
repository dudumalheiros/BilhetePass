package school.cesar.bilhetepass.dominio.atendimento.chamado;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import school.cesar.bilhetepass.dominio.Autorizacao;
import school.cesar.bilhetepass.dominio.Dinheiro;
import school.cesar.bilhetepass.dominio.atendimento.chamado.spi.IChamadoRepositorio;
import school.cesar.bilhetepass.dominio.atendimento.chamado.spi.IEquipeConsulta;
import school.cesar.bilhetepass.dominio.atendimento.chamado.spi.IEventoConsulta;
import school.cesar.bilhetepass.dominio.atendimento.chamado.spi.IPedidoConsulta;
import school.cesar.bilhetepass.dominio.atendimento.chamado.spi.IPedidoReembolso;

public final class ChamadoServico extends AgregadoServicoAbstrato<ChamadoIdentificador, Chamado, ChamadoAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe chamado com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe um chamado com o identificador %s";
	public static final String PEDIDO_INEXISTENTE_MODELO = "Não existe pedido com o identificador %s";
	public static final String PEDIDO_DE_OUTRO_MODELO = "O pedido %s não pertence ao comprador %s";
	public static final String PEDIDO_NAO_PAGO_MODELO = "O pedido %s não está pago";
	public static final String PEDIDO_CANCELADO_MODELO = "O pedido %s está cancelado";
	public static final String REEMBOLSO_EM_ANALISE_MODELO = "Já existe um chamado de reembolso em análise sobre o pedido %s";

	private static final int DIAS_PARA_REEMBOLSO_INTEGRAL = 7;
	private static final int DIAS_PARA_REEMBOLSO_PARCIAL = 2;

	private final IChamadoRepositorio repositorio;
	private final IPedidoConsulta pedidoConsulta;
	private final IPedidoReembolso pedidoReembolso;
	private final IEventoConsulta eventoConsulta;
	private final IEquipeConsulta equipeConsulta;
	private final Clock relogio;

	public ChamadoServico(ISegurancaServico segurancaServico, IChamadoRepositorio repositorio,
			IPedidoConsulta pedidoConsulta, IPedidoReembolso pedidoReembolso, IEventoConsulta eventoConsulta,
			IEquipeConsulta equipeConsulta, Clock relogio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);

		this.repositorio = Objects.requireNonNull(repositorio);
		this.pedidoConsulta = Objects.requireNonNull(pedidoConsulta);
		this.pedidoReembolso = Objects.requireNonNull(pedidoReembolso);
		this.eventoConsulta = Objects.requireNonNull(eventoConsulta);
		this.equipeConsulta = Objects.requireNonNull(equipeConsulta);
		this.relogio = Objects.requireNonNull(relogio);
	}

	@Override
	public ChamadoAutorizacoes criarAutorizacoes(Optional<ChamadoIdentificador> identificador) {
		Objects.requireNonNull(identificador);

		var usuario = getSegurancaServico().possuiAutorizacao(Autorizacao.USUARIO.name());
		var administrador = getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
		var comprador = identificador.map(this::compradorDoChamado).orElse(usuario);
		var atendente = identificador.map(this::atendenteDoEvento).orElse(administrador);

		return new ChamadoAutorizacoes(usuario, comprador || atendente, false, false, atendente, atendente, atendente);
	}

	private boolean compradorDoChamado(ChamadoIdentificador identificador) {
		if (!repositorio.existePorIdentificador(identificador)) {
			return true;
		}
		return repositorio.buscarPorIdentificador(identificador).getComprador()
				.equals(getSegurancaServico().getUsuario());
	}

	private boolean atendenteDoEvento(ChamadoIdentificador identificador) {
		if (!repositorio.existePorIdentificador(identificador)) {
			return true;
		}
		var chamado = repositorio.buscarPorIdentificador(identificador);
		return equipeConsulta.atendeEvento(getSegurancaServico().getUsuario(), chamado.getEvento());
	}

	@Override
	protected void validarInclusaoAlteracao(Chamado agregado) {
		Objects.requireNonNull(agregado);

		var pedido = agregado.getPedido();
		validarExistencia(pedidoConsulta::existe, pedido, PEDIDO_INEXISTENTE_MODELO);

		var comprador = getSegurancaServico().getUsuario();
		Validate.validState(pedidoConsulta.buscarComprador(pedido).equals(comprador), PEDIDO_DE_OUTRO_MODELO, pedido,
				comprador);

		var situacao = pedidoConsulta.buscarSituacao(pedido);
		Validate.validState(situacao != SituacaoPedido.CANCELADO, PEDIDO_CANCELADO_MODELO, pedido);

		if (agregado.getTipo() == TipoChamado.REEMBOLSO) {
			Validate.validState(situacao == SituacaoPedido.PAGO, PEDIDO_NAO_PAGO_MODELO, pedido);
			Validate.validState(!repositorio.existeReembolsoEmAnalise(pedido), REEMBOLSO_EM_ANALISE_MODELO, pedido);
		}
	}

	public Chamado abrir(ChamadoIdentificador identificador, PedidoIdentificador pedido, String assunto,
			TipoChamado tipo, Optional<MotivoReembolso> motivo, String texto) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(pedido);
		Objects.requireNonNull(tipo);
		Objects.requireNonNull(motivo);

		validarExistencia(pedidoConsulta::existe, pedido, PEDIDO_INEXISTENTE_MODELO);

		var comprador = getSegurancaServico().getUsuario();
		var mensagem = new Mensagem(new MensagemIdentificador(identificador + "-1"), comprador, texto,
				relogio.instant());

		return incluir(new Chamado(identificador, pedido, pedidoConsulta.buscarEvento(pedido), comprador, assunto,
				tipo, motivo, Optional.empty(), Optional.of(List.of(mensagem)), Optional.empty(), Optional.empty(),
				Optional.empty(), relogio.instant(), Optional.empty()));
	}

	public void responder(ChamadoIdentificador identificador, String texto) {
		Objects.requireNonNull(identificador);

		validarAutorizacao(Optional.of(identificador), ChamadoAutorizacoes::getResponder);
		validarExistencia(identificador);

		var chamado = repositorio.buscarPorIdentificador(identificador);
		repositorio.alterar(chamado.responder(getSegurancaServico().getUsuario(), texto, relogio.instant()));
	}

	public void encerrar(ChamadoIdentificador identificador, String resolucao) {
		Objects.requireNonNull(identificador);

		validarAutorizacao(Optional.of(identificador), ChamadoAutorizacoes::getEncerrar);
		validarExistencia(identificador);

		var chamado = repositorio.buscarPorIdentificador(identificador);
		repositorio.alterar(chamado.encerrar(resolucao));
	}

	public void aprovarReembolso(ChamadoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		validarAutorizacao(Optional.of(identificador), ChamadoAutorizacoes::getDecidir);
		validarExistencia(identificador);

		var chamado = repositorio.buscarPorIdentificador(identificador);
		var valor = calcularValorDoReembolso(pedidoConsulta.buscarValor(chamado.getPedido()),
				LocalDate.now(relogio), eventoConsulta.buscarData(chamado.getEvento()));

		repositorio.alterar(chamado.aprovarReembolso(valor, relogio.instant()));

		pedidoReembolso.registrarEstorno(chamado.getPedido(), valor);
		pedidoReembolso.invalidarIngressos(chamado.getPedido());
	}

	public void recusarReembolso(ChamadoIdentificador identificador, String justificativa) {
		Objects.requireNonNull(identificador);

		validarAutorizacao(Optional.of(identificador), ChamadoAutorizacoes::getDecidir);
		validarExistencia(identificador);

		var chamado = repositorio.buscarPorIdentificador(identificador);
		repositorio.alterar(chamado.recusarReembolso(justificativa, relogio.instant()));
	}

	public Dinheiro calcularValorDoReembolso(Dinheiro valorDoPedido, LocalDate dataDaSolicitacao,
			LocalDate dataDoEvento) {
		Objects.requireNonNull(valorDoPedido);
		Objects.requireNonNull(dataDaSolicitacao);
		Objects.requireNonNull(dataDoEvento);

		var dias = ChronoUnit.DAYS.between(dataDaSolicitacao, dataDoEvento);

		if (dias > DIAS_PARA_REEMBOLSO_INTEGRAL) {
			return valorDoPedido;
		}
		if (dias >= DIAS_PARA_REEMBOLSO_PARCIAL) {
			return valorDoPedido.metade();
		}
		return Dinheiro.ZERO;
	}
}
