package school.cesar.bilhetepass.dominio.financeiro.repasse;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import school.cesar.bilhetepass.dominio.Autorizacao;
import school.cesar.bilhetepass.dominio.financeiro.repasse.spi.IEventoFinanceiroConsulta;
import school.cesar.bilhetepass.dominio.financeiro.repasse.spi.IGatewayRepasse;
import school.cesar.bilhetepass.dominio.financeiro.repasse.spi.IRepasseRepositorio;

public final class RepasseServico
		extends AgregadoServicoAbstrato<RepasseIdentificador, Repasse, AgregadoAutorizacoes<Repasse>> {
	public static final long CARENCIA_EM_DIAS = 3;

	private final IRepasseRepositorio repositorio;
	private final IEventoFinanceiroConsulta eventos;
	private final IGatewayRepasse gateway;
	private final Clock relogio;

	public RepasseServico(ISegurancaServico seguranca, IRepasseRepositorio repositorio,
			IEventoFinanceiroConsulta eventos, IGatewayRepasse gateway, Clock relogio) {
		super(seguranca, repositorio, "Identificador já cadastrado: %s", "Identificador inexistente: %s");
		this.repositorio = Objects.requireNonNull(repositorio);
		this.eventos = Objects.requireNonNull(eventos);
		this.gateway = Objects.requireNonNull(gateway);
		this.relogio = Objects.requireNonNull(relogio);
	}

	@Override
	public AgregadoAutorizacoes<Repasse> criarAutorizacoes(Optional<RepasseIdentificador> identificador) {
		var usuario = getSegurancaServico().getUsuario();
		boolean administrador = administrador();
		boolean organizador = eventos.integraAlgumaEquipe(usuario);
		return new AgregadoAutorizacoes<>(organizador, organizador || administrador, administrador, false);
	}

	@Override
	public Repasse incluir(Repasse agregado) {
		throw new NaoAutorizadoExcecao("Use a solicitação de repasse");
	}

	@Override
	public Repasse buscar(RepasseIdentificador id) {
		var repasse = repositorio.buscarPorIdentificador(id);
		if (!administrador() && !repasse.organizador().equals(getSegurancaServico().getUsuario())) {
			throw new NaoAutorizadoExcecao("O repasse pertence a outro organizador");
		}
		return repasse;
	}

	public Repasse solicitar(String evento, String chavePix) {
		var usuario = getSegurancaServico().getUsuario();
		if (!eventos.integraEquipe(usuario, evento)) {
			throw new NaoAutorizadoExcecao("A solicitação exige vínculo com a equipe do evento");
		}
		var termino = eventos.termino(evento).orElseThrow(() -> new IllegalStateException("Evento inexistente"));
		Validate.validState(!LocalDateTime.now(relogio).isBefore(termino.plusDays(CARENCIA_EM_DIAS)),
				"O repasse só pode ser solicitado 3 dias após o término do evento");
		Validate.validState(!repositorio.existeAtivo(evento), "O evento já possui repasse solicitado ou pago");
		return repositorio.incluir(Repasse.solicitar(evento, usuario, chavePix, eventos.arrecadacao(evento),
				relogio.instant()));
	}

	public void pagar(RepasseIdentificador id) {
		exigirAdministrador();
		var repasse = repositorio.buscarPorIdentificador(id);
		Validate.validState(repasse.situacao() == Repasse.Situacao.SOLICITADO, "O repasse já foi analisado");
		var protocolo = gateway.transferir(repasse.chavePix(), repasse.liquido());
		repositorio.alterar(repasse.pagar(getSegurancaServico().getUsuario(), protocolo, relogio.instant()));
	}

	public void recusar(RepasseIdentificador id, String motivo) {
		exigirAdministrador();
		var repasse = repositorio.buscarPorIdentificador(id);
		repositorio.alterar(repasse.recusar(getSegurancaServico().getUsuario(), motivo, relogio.instant()));
	}

	private boolean administrador() {
		return getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
	}

	private void exigirAdministrador() {
		if (!administrador()) {
			throw new NaoAutorizadoExcecao("A análise do repasse exige perfil de administrador");
		}
	}
}
