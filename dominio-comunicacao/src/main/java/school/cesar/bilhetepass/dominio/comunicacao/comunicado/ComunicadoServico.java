package school.cesar.bilhetepass.dominio.comunicacao.comunicado;

import java.time.Clock;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import school.cesar.bilhetepass.dominio.comunicacao.comunicado.spi.ICompradoresConsulta;
import school.cesar.bilhetepass.dominio.comunicacao.comunicado.spi.IComunicadoRepositorio;
import school.cesar.bilhetepass.dominio.comunicacao.comunicado.spi.IEquipeConsulta;
import school.cesar.bilhetepass.dominio.comunicacao.seguimento.spi.ISeguimentoRepositorio;

public final class ComunicadoServico
		extends AgregadoServicoAbstrato<ComunicadoIdentificador, Comunicado, AgregadoAutorizacoes<Comunicado>> {
	private final IComunicadoRepositorio repositorio;
	private final IEquipeConsulta equipe;
	private final ICompradoresConsulta compradores;
	private final ISeguimentoRepositorio seguimentos;
	private final Clock relogio;

	public ComunicadoServico(ISegurancaServico seguranca, IComunicadoRepositorio repositorio, IEquipeConsulta equipe,
			ICompradoresConsulta compradores, ISeguimentoRepositorio seguimentos, Clock relogio) {
		super(seguranca, repositorio, "Identificador já cadastrado: %s", "Identificador inexistente: %s");
		this.repositorio = Objects.requireNonNull(repositorio);
		this.equipe = Objects.requireNonNull(equipe);
		this.compradores = Objects.requireNonNull(compradores);
		this.seguimentos = Objects.requireNonNull(seguimentos);
		this.relogio = Objects.requireNonNull(relogio);
	}

	@Override
	public AgregadoAutorizacoes<Comunicado> criarAutorizacoes(Optional<ComunicadoIdentificador> identificador) {
		// A pesquisa já devolve apenas os comunicados do autor ou dos destinatários.
		var usuario = getSegurancaServico().getUsuario();
		boolean podeEnviar = equipe.integraAlgumaEquipe(usuario);
		return new AgregadoAutorizacoes<>(podeEnviar, true, false, false);
	}

	public Comunicado enviarPorLote(String evento, String lote, String assunto, String texto, List<String> opcoes) {
		var autor = autorDaEquipe(evento);
		Validate.notBlank(lote, "Informe o lote");
		var destinatarios = compradores.compradoresDoLote(evento, lote);
		Validate.validState(!destinatarios.isEmpty(), "O lote não possui compradores com pedido aprovado");
		return repositorio.incluir(new Comunicado(Optional.empty(), evento, Optional.of(lote),
				Comunicado.Audiencia.LOTE, autor, assunto, texto, opcoes, List.of(), destinatarios, relogio.instant()));
	}

	public Comunicado enviarAosSeguidores(String evento, String assunto, String texto, List<String> opcoes) {
		var autor = autorDaEquipe(evento);
		var destinatarios = seguimentos.seguidoresDe(autor);
		Validate.validState(!destinatarios.isEmpty(), "Você ainda não possui seguidores");
		return repositorio.incluir(new Comunicado(Optional.empty(), evento, Optional.empty(),
				Comunicado.Audiencia.SEGUIDORES, autor, assunto, texto, opcoes, List.of(), destinatarios,
				relogio.instant()));
	}

	public void votar(ComunicadoIdentificador id, int opcao) {
		var usuario = getSegurancaServico().getUsuario();
		var comunicado = repositorio.buscarPorIdentificador(id);
		repositorio.alterar(comunicado.votar(usuario, opcao));
	}

	@Override
	public Comunicado buscar(ComunicadoIdentificador id) {
		var usuario = getSegurancaServico().getUsuario();
		var comunicado = repositorio.buscarPorIdentificador(id);
		if (!comunicado.autor().equals(usuario) && !comunicado.destinadoA(usuario)) {
			throw new NaoAutorizadoExcecao("O comunicado não foi enviado para você");
		}
		return comunicado;
	}

	@Override
	public Comunicado incluir(Comunicado agregado) {
		throw new NaoAutorizadoExcecao("Use o envio por lote ou aos seguidores");
	}

	private String autorDaEquipe(String evento) {
		var usuario = getSegurancaServico().getUsuario();
		if (!equipe.integraEquipe(usuario, evento)) {
			throw new NaoAutorizadoExcecao("O envio exige vínculo com a equipe do evento");
		}
		return usuario;
	}
}
