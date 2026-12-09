package school.cesar.bilhetepass.dominio.comunidade.publicacao;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.spi.IEquipeComunidadeConsulta;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.spi.IPresencaConsulta;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.spi.IPublicacaoRepositorio;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;

public final class PublicacaoServico extends AgregadoServicoAbstrato<PublicacaoIdentificador, Publicacao, AgregadoAutorizacoes<Publicacao>> {
	private final IPublicacaoRepositorio repositorio;
	private final IPresencaConsulta presenca;
	private final IEquipeComunidadeConsulta equipe;

	public PublicacaoServico(ISegurancaServico seguranca, IPublicacaoRepositorio repositorio,
			IPresencaConsulta presenca, IEquipeComunidadeConsulta equipe) {
		super(seguranca, repositorio, "Identificador já cadastrado: %s", "Identificador inexistente: %s");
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
		return publicar(evento, Publicacao.Tipo.PERGUNTA, texto, Optional.empty(), Optional.empty(), false);
	}

	public Publicacao comentar(EventoIdentificador evento, String texto) {
		return publicar(evento, Publicacao.Tipo.COMENTARIO, texto, Optional.empty(), Optional.empty(), false);
	}

	public Publicacao responder(PublicacaoIdentificador origem, String texto, boolean oficial) {
		var conversa = buscar(origem);
		if (conversa.perguntaDe(getSegurancaServico().getUsuario())) {
			throw new NaoAutorizadoExcecao("Você não pode responder à própria pergunta");
		}
		Validate.validState(!conversa.apagada(), "Pergunta apagada");
		if (organizador() && conversa.tipo() != Publicacao.Tipo.PERGUNTA) {
			throw new NaoAutorizadoExcecao("O organizador só pode responder perguntas");
		}
		if (oficial && !equipe.integraEquipe(getSegurancaServico().getUsuario(), conversa.evento())) {
			throw new NaoAutorizadoExcecao("Resposta oficial restrita à equipe do evento");
		}
		return publicar(conversa.evento(), Publicacao.Tipo.RESPOSTA, texto, Optional.of(origem), Optional.empty(), oficial);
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
