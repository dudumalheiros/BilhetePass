package school.cesar.bilhetepass.dominio.eventos.evento;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import school.cesar.bilhetepass.dominio.Autorizacao;
import school.cesar.bilhetepass.dominio.eventos.evento.spi.IEventoRepositorio;
import school.cesar.bilhetepass.dominio.eventos.evento.spi.ILocalConsulta;
import school.cesar.bilhetepass.dominio.eventos.evento.spi.IPedidoCancelamento;

public final class EventoServico extends AgregadoServicoAbstrato<EventoIdentificador, Evento, EventoAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe evento com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe um evento com o identificador %s";
	public static final String NOME_EXISTENTE_MODELO = "Já existe um evento com o nome %s";
	public static final String LOCAL_INEXISTENTE_MODELO = "Não existe local com o identificador %s";
	public static final String PUBLICACAO_INDEVIDA = "O evento só pode ser publicado pela ação de publicação";
	public static final String DATA_IMUTAVEL = "A data do evento só pode ser alterada pela ação de reagendamento";

	private final IEventoRepositorio repositorio;
	private final ILocalConsulta localConsulta;
	private final IPedidoCancelamento pedidoCancelamento;
	private final Clock relogio;

	public EventoServico(ISegurancaServico segurancaServico, IEventoRepositorio repositorio,
			ILocalConsulta localConsulta, IPedidoCancelamento pedidoCancelamento, Clock relogio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);

		this.repositorio = Objects.requireNonNull(repositorio);
		this.localConsulta = Objects.requireNonNull(localConsulta);
		this.pedidoCancelamento = Objects.requireNonNull(pedidoCancelamento);
		this.relogio = Objects.requireNonNull(relogio);
	}

	@Override
	public EventoAutorizacoes criarAutorizacoes(Optional<EventoIdentificador> identificador) {
		Objects.requireNonNull(identificador);

		var administrador = getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
		return new EventoAutorizacoes(administrador, true, administrador, administrador, administrador, administrador,
				administrador);
	}

	@Override
	protected void validarInclusao(Evento agregado) {
		Objects.requireNonNull(agregado);

		Validate.isTrue(agregado.getSituacao() == SituacaoEvento.RASCUNHO, PUBLICACAO_INDEVIDA);
	}

	@Override
	protected void validarInclusaoAlteracao(Evento agregado) {
		Objects.requireNonNull(agregado);

		validarExistencia(localConsulta::existe, agregado.getLocal(), LOCAL_INEXISTENTE_MODELO);

		validarInexistencia(nome -> repositorio.existePorNome(nome, agregado.getIdentificador()), agregado.getNome(),
				NOME_EXISTENTE_MODELO);
	}

	@Override
	protected void validarAlteracao(Evento agregado) {
		Objects.requireNonNull(agregado);

		var identificador = agregado.getIdentificador().orElseThrow();
		var evento = repositorio.buscarPorIdentificador(identificador);

		Validate.validState(agregado.getInicio().equals(evento.getInicio()), DATA_IMUTAVEL);
		Validate.validState(agregado.getTermino().equals(evento.getTermino()), DATA_IMUTAVEL);
		Validate.validState(agregado.getSituacao() == evento.getSituacao(), PUBLICACAO_INDEVIDA);
	}

	@Override
	protected void validarExclusao(EventoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		var evento = repositorio.buscarPorIdentificador(identificador);
		Validate.validState(!evento.publicado(), Evento.JA_PUBLICADO_MODELO, identificador);
	}

	public void publicar(EventoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		validarAutorizacao(Optional.of(identificador), EventoAutorizacoes::getPublicar);
		validarExistencia(identificador);

		var evento = repositorio.buscarPorIdentificador(identificador);
		var capacidade = localConsulta.buscarCapacidade(evento.getLocal());
		repositorio.alterar(evento.publicar(agora(), capacidade));
	}

	public void reagendar(EventoIdentificador identificador, LocalDateTime novoInicio,
			LocalDateTime novoTermino) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(novoInicio);
		Objects.requireNonNull(novoTermino);

		validarAutorizacao(Optional.of(identificador), EventoAutorizacoes::getReagendar);
		validarExistencia(identificador);

		var evento = repositorio.buscarPorIdentificador(identificador);
		repositorio.alterar(evento.reagendar(novoInicio, novoTermino));
	}

	public void cancelar(EventoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		validarAutorizacao(Optional.of(identificador), EventoAutorizacoes::getCancelar);
		validarExistencia(identificador);

		var evento = repositorio.buscarPorIdentificador(identificador);
		repositorio.alterar(evento.cancelar());

		pedidoCancelamento.cancelarReservasPendentesDoEvento(identificador);
		pedidoCancelamento.invalidarIngressosDoEvento(identificador);
		pedidoCancelamento.estornarIntegralmentePedidosDoEvento(identificador);
	}

	private LocalDateTime agora() {
		return LocalDateTime.now(relogio);
	}
}
