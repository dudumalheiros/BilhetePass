package school.cesar.bilhetepass.dominio.comunidade.denuncia;

import school.cesar.bilhetepass.dominio.Autorizacao;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.Publicacao.Tipo;
import java.time.Clock;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import school.cesar.bilhetepass.dominio.comunidade.denuncia.spi.IDenunciaRepositorio;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.DecisaoModeracao;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.PublicacaoIdentificador;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.spi.IEquipeComunidadeConsulta;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.spi.IPublicacaoRepositorio;

public final class DenunciaServico extends AgregadoServicoAbstrato<DenunciaIdentificador, Denuncia, AgregadoAutorizacoes<Denuncia>> {
	private final IDenunciaRepositorio repositorio;
	private final IPublicacaoRepositorio publicacoes;
	private final IEquipeComunidadeConsulta equipe;
	private final Clock relogio;

	public DenunciaServico(ISegurancaServico seguranca, IDenunciaRepositorio repositorio,
			IPublicacaoRepositorio publicacoes, IEquipeComunidadeConsulta equipe, Clock relogio) {
		super(seguranca, repositorio, "Identificador já cadastrado: %s", "Identificador inexistente: %s");
		this.repositorio = Objects.requireNonNull(repositorio);
		this.publicacoes = Objects.requireNonNull(publicacoes);
		this.equipe = Objects.requireNonNull(equipe);
		this.relogio = Objects.requireNonNull(relogio);
	}

	@Override
	public AgregadoAutorizacoes<Denuncia> criarAutorizacoes(Optional<DenunciaIdentificador> identificador) {
		// A pesquisa filtra cada linha pelo usuário ou pela visibilidade pública.
		if (identificador.isEmpty()) return new AgregadoAutorizacoes<>(false, true, false, false);
		var usuario = getSegurancaServico().getUsuario();
		boolean podeAnalisar = identificador.map(repositorio::buscarPorIdentificador)
				.map(d -> publicacoes.buscarPorIdentificador(d.publicacao()))
				.map(p -> equipe.integraEquipe(usuario, p.evento())).orElse(false);
		return new AgregadoAutorizacoes<>(false, podeAnalisar, false, false);
	}

	public static final String AVALIACAO_NAO_DENUNCIAVEL = "Avaliações não podem ser denunciadas: a equipe do evento pode ocultá-las ou restaurá-las";

	public Denuncia denunciar(PublicacaoIdentificador id, String motivo) {
		var publicacao = publicacoes.buscarPorIdentificador(id);
		var usuario = getSegurancaServico().getUsuario();
		if (publicacao.tipo() == Tipo.AVALIACAO) {
			throw new NaoAutorizadoExcecao(AVALIACAO_NAO_DENUNCIAVEL);
		}
		if (publicacao.perguntaDe(usuario)) {
			throw new NaoAutorizadoExcecao("Você não pode denunciar a própria pergunta");
		}
		boolean propriaResposta = publicacao.tipo() == Tipo.RESPOSTA && publicacao.autor().equals(usuario);
		if ((publicacao.tipo() == Tipo.PERGUNTA || propriaResposta)
				&& getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())) {
			throw new NaoAutorizadoExcecao("O organizador não pode denunciar perguntas ou suas próprias respostas");
		}
		Validate.validState(publicacao.visivel(), "A publicação não está visível");
		return repositorio.incluir(new Denuncia(Optional.empty(), id, usuario, motivo,
				relogio.instant(), Optional.empty()));
	}

	public void decidir(DenunciaIdentificador id, DecisaoModeracao.Acao acao, String motivo) {
		var denuncia = repositorio.buscarPorIdentificador(id);
		var publicacao = publicacoes.buscarPorIdentificador(denuncia.publicacao());
		var usuario = getSegurancaServico().getUsuario();
		if (!equipe.integraEquipe(usuario, publicacao.evento())) {
			throw new NaoAutorizadoExcecao("A decisão exige vínculo com a equipe do evento");
		}
		var decisao = new DecisaoModeracao(id, acao, usuario, motivo, relogio.instant());
		repositorio.registrarDecisao(denuncia, denuncia.decidir(acao), publicacao.moderar(decisao));
	}
}
