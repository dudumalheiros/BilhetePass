package school.cesar.bilhetepass.dominio.atendimento.autorizacaodecategoriaespecial;

import school.cesar.bilhetepass.dominio.Autorizacao;
import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import school.cesar.bilhetepass.dominio.atendimento.autorizacaodecategoriaespecial.spi.IAutorizacaoDeCategoriaEspecialRepositorio;
import school.cesar.bilhetepass.dominio.atendimento.chamado.EventoIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.chamado.spi.IEquipeConsulta;

public abstract class AutorizacaoDeCategoriaEspecialServico extends AgregadoServicoAbstrato<AutorizacaoIdentificador, AutorizacaoDeCategoriaEspecial, AgregadoAutorizacoes<AutorizacaoDeCategoriaEspecial>> {
	/** Única categoria especial oferecida; é o nome que vendas usa para cobrar metade do preço. */
	public static final String MEIA_ENTRADA = "Meia-entrada";
	public static final String SOMENTE_MEIA_ENTRADA = "A categoria especial disponível é somente a meia-entrada";
	public static final String EVENTO_ENCERRADO = "O evento já terminou: não é possível solicitar categoria especial";

	private final IAutorizacaoDeCategoriaEspecialRepositorio repositorio;
	private final IEquipeConsulta equipe;
	private final Clock relogio;

	/** Cria o serviço com os adaptadores do contexto que utilizará a funcionalidade. */
	public static AutorizacaoDeCategoriaEspecialServico criar(ISegurancaServico seguranca,
			IAutorizacaoDeCategoriaEspecialRepositorio repositorio, IEquipeConsulta equipe, Clock relogio) {
		return new AutorizacaoDeCategoriaEspecialServico(seguranca, repositorio, equipe, relogio) {};
	}

	private AutorizacaoDeCategoriaEspecialServico(ISegurancaServico seguranca, IAutorizacaoDeCategoriaEspecialRepositorio repositorio,
			IEquipeConsulta equipe, Clock relogio) {
		super(seguranca, repositorio, "Identificador já cadastrado: %s", "Identificador inexistente: %s");
		this.repositorio = Objects.requireNonNull(repositorio);
		this.equipe = Objects.requireNonNull(equipe);
		this.relogio = Objects.requireNonNull(relogio);
	}

	@Override
	public AgregadoAutorizacoes<AutorizacaoDeCategoriaEspecial> criarAutorizacoes(Optional<AutorizacaoIdentificador> identificador) {
		// A pesquisa filtra cada linha pelo usuário ou pela visibilidade pública.
		if (identificador.isEmpty()) return new AgregadoAutorizacoes<>(false, true, false, false);
		var usuario = getSegurancaServico().getUsuario();
		var consultar = identificador.map(repositorio::buscarPorIdentificador)
				.map(a -> a.comprador().equals(usuario) || equipe.atendeEvento(usuario, a.evento())).orElse(false);
		return new AgregadoAutorizacoes<>(false, consultar, false, false);
	}

	public AutorizacaoDeCategoriaEspecial solicitar(EventoIdentificador evento, String categoria, String comprovante) {
		if (getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())) {
			throw new NaoAutorizadoExcecao("O organizador pode apenas analisar solicitações de categoria especial");
		}
		Objects.requireNonNull(evento, "Informe o evento");
		Validate.notBlank(categoria, "Informe a categoria");
		Validate.isTrue(MEIA_ENTRADA.equalsIgnoreCase(categoria.strip()), SOMENTE_MEIA_ENTRADA);
		var termino = repositorio.terminoDoEventoPublicado(evento);
		Validate.validState(relogio.instant().isBefore(termino), EVENTO_ENCERRADO);
		return repositorio.incluir(new AutorizacaoDeCategoriaEspecial(Optional.empty(), evento,
				getSegurancaServico().getUsuario(), MEIA_ENTRADA, comprovante, Optional.empty()));
	}

	public void aprovar(AutorizacaoIdentificador id) {
		var solicitacao = paraAnalise(id);
		var inicio = relogio.instant();
		var termino = repositorio.terminoDoEventoPublicado(solicitacao.evento());
		if (!inicio.isBefore(termino)) throw new IllegalStateException("O evento já terminou");
		var vigencia = new AutorizacaoDeCategoriaEspecial.Vigencia(inicio, termino);
		decidir(solicitacao, Optional.of(vigencia), Optional.empty());
	}

	public void aprovar(AutorizacaoIdentificador id, Instant inicio, Instant vencimento) {
		var vigencia = new AutorizacaoDeCategoriaEspecial.Vigencia(inicio, vencimento);
		decidir(paraAnalise(id), Optional.of(vigencia), Optional.empty());
	}

	public void recusar(AutorizacaoIdentificador id, String motivo) {
		decidir(paraAnalise(id), Optional.empty(), Optional.of(motivo));
	}

	private AutorizacaoDeCategoriaEspecial paraAnalise(AutorizacaoIdentificador id) {
		var solicitacao = repositorio.buscarPorIdentificador(id);
		var usuario = getSegurancaServico().getUsuario();
		if (!equipe.atendeEvento(usuario, solicitacao.evento())) {
			throw new NaoAutorizadoExcecao("A análise exige autorização para o evento");
		}
		return solicitacao;
	}

	private void decidir(AutorizacaoDeCategoriaEspecial solicitacao, Optional<AutorizacaoDeCategoriaEspecial.Vigencia> vigencia,
			Optional<String> motivo) {
		var decisao = new AutorizacaoDeCategoriaEspecial.Decisao(getSegurancaServico().getUsuario(), relogio.instant(), vigencia, motivo);
		repositorio.alterar(solicitacao.decidir(decisao));
	}
}
