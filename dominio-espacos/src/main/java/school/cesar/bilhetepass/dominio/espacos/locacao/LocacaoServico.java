package school.cesar.bilhetepass.dominio.espacos.locacao;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import school.cesar.bilhetepass.dominio.Autorizacao;
import school.cesar.bilhetepass.dominio.espacos.locacao.spi.IEspacoConsulta;
import school.cesar.bilhetepass.dominio.espacos.locacao.spi.IGatewayPagamento;
import school.cesar.bilhetepass.dominio.espacos.locacao.spi.ILocacaoRepositorio;

public final class LocacaoServico
		extends AgregadoServicoAbstrato<LocacaoIdentificador, Locacao, AgregadoAutorizacoes<Locacao>> {
	private final ILocacaoRepositorio repositorio;
	private final IEspacoConsulta espacos;
	private final IGatewayPagamento gateway;
	private final Clock relogio;

	public LocacaoServico(ISegurancaServico seguranca, ILocacaoRepositorio repositorio, IEspacoConsulta espacos,
			IGatewayPagamento gateway, Clock relogio) {
		super(seguranca, repositorio, "Identificador já cadastrado: %s", "Identificador inexistente: %s");
		this.repositorio = Objects.requireNonNull(repositorio);
		this.espacos = Objects.requireNonNull(espacos);
		this.gateway = Objects.requireNonNull(gateway);
		this.relogio = Objects.requireNonNull(relogio);
	}

	@Override
	public AgregadoAutorizacoes<Locacao> criarAutorizacoes(Optional<LocacaoIdentificador> identificador) {
		return new AgregadoAutorizacoes<>(true, true, false, false);
	}

	@Override
	public Locacao incluir(Locacao agregado) {
		throw new NaoAutorizadoExcecao("Use a solicitação de locação");
	}

	@Override
	public Locacao buscar(LocacaoIdentificador id) {
		var locacao = repositorio.buscarPorIdentificador(id);
		if (!administrador() && !locacao.locatario().equals(getSegurancaServico().getUsuario())) {
			throw new NaoAutorizadoExcecao("A locação pertence a outro usuário");
		}
		return locacao;
	}

	public Locacao solicitar(String espaco, String finalidade, int publico, LocalDateTime inicio, LocalDateTime fim) {
		var local = espacos.buscar(espaco).orElseThrow(() -> new IllegalStateException("Espaço inexistente"));
		var agora = LocalDateTime.now(relogio);
		var locacao = Locacao.solicitar(local.codigo(), local.capacidade(), local.valorHora(),
				getSegurancaServico().getUsuario(), finalidade, publico, inicio, fim, agora, relogio.instant());
		Validate.validState(!repositorio.existeConflito(local.codigo(), inicio, fim, validasDesde(relogio.instant())),
				"O espaço já está reservado no período informado");
		return repositorio.incluir(locacao);
	}

	public void pagar(LocacaoIdentificador id, Locacao.FormaPagamento forma) {
		var locacao = buscar(id);
		Validate.validState(locacao.locatario().equals(getSegurancaServico().getUsuario()),
				"Somente o locatário paga a locação");
		var instante = relogio.instant();
		Validate.validState(locacao.situacao() == Locacao.Situacao.AGUARDANDO_PAGAMENTO,
				"A locação não aguarda pagamento");
		Validate.validState(!instante.isAfter(locacao.solicitadaEm().plusSeconds(Locacao.PRAZO_PAGAMENTO_MINUTOS * 60)),
				"O prazo de 30 minutos para pagamento expirou");
		var protocolo = gateway.cobrar(forma, locacao.valor());
		repositorio.alterar(locacao.pagar(forma, protocolo, instante));
	}

	public void cancelar(LocacaoIdentificador id) {
		var locacao = buscar(id);
		repositorio.alterar(locacao.cancelar(LocalDateTime.now(relogio)));
	}

	public static Instant validasDesde(Instant agora) {
		return agora.minusSeconds(Locacao.PRAZO_PAGAMENTO_MINUTOS * 60);
	}

	private boolean administrador() {
		return getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
	}
}
