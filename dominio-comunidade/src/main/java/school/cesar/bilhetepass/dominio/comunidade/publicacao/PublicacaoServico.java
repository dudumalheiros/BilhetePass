package school.cesar.bilhetepass.dominio.comunidade.publicacao;

import java.time.Clock;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.spi.IEquipeComunidadeConsulta;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.spi.IEventoComunidadeConsulta;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.spi.IPresencaConsulta;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.spi.IPublicacaoRepositorio;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;

public final class PublicacaoServico extends AgregadoServicoAbstrato<PublicacaoIdentificador, Publicacao, AgregadoAutorizacoes<Publicacao>> {
	public static final String EVENTO_ENCERRADO = "O evento já terminou: não é possível enviar perguntas ou comentários";

	private final IPublicacaoRepositorio repositorio;
	private final IEventoComunidadeConsulta eventos;
	private final Clock relogio;
	private final IPresencaConsulta presenca;
	private final IEquipeComunidadeConsulta equipe;

	public PublicacaoServico(ISegurancaServico seguranca, IPublicacaoRepositorio repositorio,
			IPresencaConsulta presenca, IEquipeComunidadeConsulta equipe, IEventoComunidadeConsulta eventos, Clock relogio) {
		super(seguranca, repositorio, "Identificador já cadastrado: %s", "Identificador inexistente: %s");
		this.eventos = Objects.requireNonNull(eventos);
		this.relogio = Objects.requireNonNull(relogio);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.presenca = Objects.requireNonNull(presenca);
		this.equipe = Objects.requireNonNull(equipe);
	}

	@Override
	public AgregadoAutorizacoes<Publicacao> criarAutorizacoes(Optional<PublicacaoIdentificador> identificador) {
		// A pesquisa filtra cada linha pelo usuário ou pela visibilidade pública.
		if (identificador.isEmpty()) return new AgregadoAutorizacoes<>(false, true, false, false);
		boolean visivel = identificador.map(repositorio::buscarPorIdentificador).map(Publicacao::visivel).orElse(false);
		return new AgregadoAutorizacoes<>(false, visivel, false, false);
	}

	public Publicacao perguntar(EventoIdentificador evento, String texto) {
		exigirEventoEmAndamento(evento);
		return publicar(evento, Publicacao.Tipo.PERGUNTA, texto, Optional.empty(), Optional.empty(), false);
	}

	public Publicacao comentar(EventoIdentificador evento, String texto) {
		exigirEventoEmAndamento(evento);
		return publicar(evento, Publicacao.Tipo.COMENTARIO, texto, Optional.empty(), Optional.empty(), false);
	}

	public Publicacao responder(PublicacaoIdentificador origem, String texto, boolean oficial) {
		var conversa = buscar(origem);
		if (conversa.perguntaDe(getSegurancaServico().getUsuario())) {
			throw new NaoAutorizadoExcecao("Você não pode responder à própria pergunta");
		}
		Validate.validState(!conversa.apagada(), "Pergunta apagada");
		if (organizador() && conversa.tipo() != Publicacao.Tipo.PERGUNTA && conversa.tipo() != Publicacao.Tipo.AVALIACAO) {
			throw new NaoAutorizadoExcecao("O organizador só pode responder perguntas e avaliações");
		}
		if (oficial && !equipe.integraEquipe(getSegurancaServico().getUsuario(), conversa.evento())) {
			throw new NaoAutorizadoExcecao("Resposta oficial restrita à equipe do evento");
		}
		return publicar(conversa.evento(), Publicacao.Tipo.RESPOSTA, texto, Optional.of(origem), Optional.empty(), oficial);
	}

	/**
	 * Avaliações não passam por denúncia: a equipe do evento as oculta ou restaura
	 * diretamente, e a decisão fica no histórico da avaliação.
	 */
	public void moderarAvaliacao(PublicacaoIdentificador id, DecisaoModeracao.Acao acao, String motivo) {
		Objects.requireNonNull(acao);
		// Leitura direta: uma avaliação oculta não é visível, mas pode ser restaurada.
		var avaliacao = repositorio.buscarPorIdentificador(id);
		Validate.isTrue(avaliacao.tipo() == Publicacao.Tipo.AVALIACAO, "Somente avaliações são moderadas diretamente");
		Validate.isTrue(acao != DecisaoModeracao.Acao.MANTER, "Escolha ocultar ou restaurar a avaliação");
		var usuario = getSegurancaServico().getUsuario();
		if (!equipe.integraEquipe(usuario, avaliacao.evento())) {
			throw new NaoAutorizadoExcecao("A moderação exige vínculo com a equipe do evento");
		}
		if (acao == DecisaoModeracao.Acao.OCULTAR) {
			Validate.validState(avaliacao.visivel(), "A avaliação não está visível");
		}
		var decisao = new DecisaoModeracao(Optional.empty(), acao, usuario, motivo, relogio.instant());
		repositorio.alterar(avaliacao.moderar(decisao));
	}

	/** Avaliações ocultadas no evento, consultadas somente pela equipe para restaurá-las. */
	public List<Publicacao> avaliacoesOcultas(EventoIdentificador evento) {
		if (!equipe.integraEquipe(getSegurancaServico().getUsuario(), evento)) {
			throw new NaoAutorizadoExcecao("A moderação exige vínculo com a equipe do evento");
		}
		return repositorio.buscarAvaliacoesOcultas(evento);
	}

	/** Perguntas e comentários novos só são aceitos até o término do evento. */
	private void exigirEventoEmAndamento(EventoIdentificador evento) {
		Validate.validState(!eventos.encerrado(evento), EVENTO_ENCERRADO);
	}

	public boolean encerrado(EventoIdentificador evento) {
		return eventos.encerrado(evento);
	}

	public boolean organizador() {
		return getSegurancaServico().possuiAutorizacao(school.cesar.bilhetepass.dominio.Autorizacao.ADMINISTRADOR.name());
	}

	public boolean integraEquipe(EventoIdentificador evento) {
		return equipe.integraEquipe(getSegurancaServico().getUsuario(), evento);
	}

	public boolean compareceu(EventoIdentificador evento) {
		return presenca.compareceu(evento, getSegurancaServico().getUsuario());
	}

	public Optional<Publicacao> minhaAvaliacao(EventoIdentificador evento) {
		return repositorio.buscarAvaliacao(evento, getSegurancaServico().getUsuario());
	}

	public Publicacao avaliar(EventoIdentificador evento, int nota, String comentario) {
		var autor = getSegurancaServico().getUsuario();
		Validate.validState(presenca.compareceu(evento, autor), "A avaliação exige check-in no evento");
		Validate.validState(repositorio.buscarAvaliacao(evento, autor).isEmpty(), "O titular já avaliou o evento");
		return publicar(evento, Publicacao.Tipo.AVALIACAO, comentario, Optional.empty(), Optional.of(nota), false);
	}

	private Publicacao publicar(EventoIdentificador evento, Publicacao.Tipo tipo, String texto,
			Optional<PublicacaoIdentificador> origem, Optional<Integer> nota, boolean oficial) {
		if (tipo != Publicacao.Tipo.RESPOSTA && organizador()) {
			throw new NaoAutorizadoExcecao("O organizador só pode responder perguntas");
		}
		return repositorio.incluir(new Publicacao(Optional.empty(), evento, getSegurancaServico().getUsuario(),
				tipo, texto, origem, nota, oficial, false, List.of()));
	}

	public void apagar(PublicacaoIdentificador id) {
		if (!buscar(id).perguntaDe(getSegurancaServico().getUsuario())) {
			throw new NaoAutorizadoExcecao("Somente o autor pode apagar a pergunta");
		}
		repositorio.apagarPergunta(id);
	}

	public void editar(PublicacaoIdentificador id, String texto) {
		var atual = buscar(id);
		repositorio.alterar(atual.editar(getSegurancaServico().getUsuario(), texto, atual.nota()));
	}

	public void revisarAvaliacao(PublicacaoIdentificador id, int nota, String comentario) {
		var atual = buscar(id);
		repositorio.alterar(atual.editar(getSegurancaServico().getUsuario(), comentario, Optional.of(nota)));
	}

	// Comando interno da portaria, entregue juntamente com a reversão.
	public void registrarReversaoDeCheckin(EventoIdentificador evento, String titular) {
		repositorio.buscarAvaliacao(evento, titular).filter(p -> !p.presencaRevertida())
				.ifPresent(p -> repositorio.alterar(p.retirarPorReversaoDeCheckin()));
	}
}
