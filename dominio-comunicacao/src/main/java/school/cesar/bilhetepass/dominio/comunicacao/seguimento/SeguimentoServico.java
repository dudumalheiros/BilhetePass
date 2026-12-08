package school.cesar.bilhetepass.dominio.comunicacao.seguimento;

import java.time.Clock;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import school.cesar.bilhetepass.dominio.comunicacao.comunicado.spi.IEquipeConsulta;
import school.cesar.bilhetepass.dominio.comunicacao.seguimento.spi.ISeguimentoRepositorio;

public final class SeguimentoServico
		extends AgregadoServicoAbstrato<SeguimentoIdentificador, Seguimento, AgregadoAutorizacoes<Seguimento>> {
	private final ISeguimentoRepositorio repositorio;
	private final IEquipeConsulta equipe;
	private final Clock relogio;

	public SeguimentoServico(ISegurancaServico seguranca, ISeguimentoRepositorio repositorio, IEquipeConsulta equipe,
			Clock relogio) {
		super(seguranca, repositorio, "Identificador já cadastrado: %s", "Identificador inexistente: %s");
		this.repositorio = Objects.requireNonNull(repositorio);
		this.equipe = Objects.requireNonNull(equipe);
		this.relogio = Objects.requireNonNull(relogio);
	}

	@Override
	public AgregadoAutorizacoes<Seguimento> criarAutorizacoes(Optional<SeguimentoIdentificador> identificador) {
		return new AgregadoAutorizacoes<>(true, true, false, true);
	}

	public Seguimento seguir(String organizador) {
		var usuario = getSegurancaServico().getUsuario();
		Validate.validState(equipe.integraAlgumaEquipe(organizador), "O usuário informado não é organizador de eventos");
		Validate.validState(repositorio.buscarPor(usuario, organizador).isEmpty(), "Você já segue este organizador");
		return repositorio.incluir(new Seguimento(Optional.empty(), usuario, organizador, relogio.instant()));
	}

	public void deixarDeSeguir(String organizador) {
		var usuario = getSegurancaServico().getUsuario();
		var seguimento = repositorio.buscarPor(usuario, organizador)
				.orElseThrow(() -> new IllegalStateException("Você não segue este organizador"));
		repositorio.excluir(seguimento.identificador().orElseThrow());
	}
}
