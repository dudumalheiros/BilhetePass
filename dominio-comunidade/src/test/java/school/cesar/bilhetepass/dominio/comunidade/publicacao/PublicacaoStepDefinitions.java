package school.cesar.bilhetepass.dominio.comunidade.publicacao;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.*;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.pt.*;
import school.cesar.bilhetepass.dominio.comunidade.denuncia.*;
import school.cesar.bilhetepass.dominio.comunidade.denuncia.spi.IDenunciaRepositorio;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.spi.*;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;

public class PublicacaoStepDefinitions {
	private final EventoIdentificador jazz = new EventoIdentificador("Jazz");
	private final EventoIdentificador rock = new EventoIdentificador("Rock");
	private final IPublicacaoRepositorio posts = mock(IPublicacaoRepositorio.class);
	private final IDenunciaRepositorio casos = mock(IDenunciaRepositorio.class);
	private final IPresencaConsulta portaria = mock(IPresencaConsulta.class);
	private final IEquipeComunidadeConsulta equipe = mock(IEquipeComunidadeConsulta.class);
	private final ISegurancaServico seguranca = mock(ISegurancaServico.class);
	private final IEventoComunidadeConsulta agenda = mock(IEventoComunidadeConsulta.class);
	private final PublicacaoServico comunidade = new PublicacaoServico(seguranca, posts, portaria, equipe, agenda,
			Clock.fixed(Instant.parse("2027-03-10T18:00:00Z"), ZoneOffset.UTC));
	private final DenunciaServico moderacao = new DenunciaServico(seguranca, casos, posts, equipe,
			Clock.fixed(Instant.parse("2027-03-10T18:00:00Z"), ZoneOffset.UTC));
	private final Map<PublicacaoIdentificador, Publicacao> historico = new LinkedHashMap<>();
	private final DenunciaIdentificador caso = new DenunciaIdentificador("D1");
	private String usuario = "Ana";
	private PublicacaoIdentificador alvo;
	private Publicacao resposta;
	private Denuncia denuncia;

	@Dado("que o Jazz já terminou")
	public void encerrarJazz() {
		when(agenda.encerrado(jazz)).thenReturn(true);
	}

	@Então("Ana não consegue perguntar nem comentar no Jazz")
	public void conferirEventoEncerrado() {
		usuario = "Ana";
		var pergunta = assertThrows(IllegalStateException.class, () -> comunidade.perguntar(jazz, "Ainda vale?"));
		assertEquals(PublicacaoServico.EVENTO_ENCERRADO, pergunta.getMessage());
		var comentario = assertThrows(IllegalStateException.class, () -> comunidade.comentar(jazz, "Foi ótimo"));
		assertEquals(PublicacaoServico.EVENTO_ENCERRADO, comentario.getMessage());
		verify(posts, never()).incluir(any());
	}

	@Quando("o organizador responde à pergunta de Ana")
	public void responderComoOrganizador() {
		usuario = "Organizador";
		when(seguranca.possuiAutorizacao("ADMINISTRADOR")).thenReturn(true);
		resposta = comunidade.responder(alvo, "Às 16h", false);
	}

	@Então("sua resposta é registrada e ele não pode abrir uma pergunta")
	public void conferirRestricaoOrganizador() {
		assertEquals(Optional.of(alvo), resposta.respostaA());
		assertThrows(NaoAutorizadoExcecao.class, () -> moderacao.denunciar(alvo, "Motivo"));
		assertThrows(NaoAutorizadoExcecao.class, () -> moderacao.denunciar(resposta.identificador().orElseThrow(), "Motivo"));
		assertThrows(NaoAutorizadoExcecao.class, () -> comunidade.perguntar(jazz, "Outra pergunta?"));
		assertEquals(2, historico.size());
	}

	@Então("Ana pode apagar sua pergunta e não pode responder ou denunciá-la")
	public void conferirAcoesDaAutora() {
		assertThrows(NaoAutorizadoExcecao.class, () -> comunidade.responder(alvo, "Resposta", false));
		assertThrows(NaoAutorizadoExcecao.class, () -> moderacao.denunciar(alvo, "Motivo"));
		usuario = "Bruno";
		assertThrows(NaoAutorizadoExcecao.class, () -> comunidade.apagar(alvo));
		usuario = "Ana";
		comunidade.apagar(alvo);
		verify(posts).apagarPergunta(alvo);
	}

	private void pergunta() {
		usuario = "Ana";
		alvo = comunidade.perguntar(jazz, "Que horas abre?").identificador().orElseThrow();
	}

	private Publicacao atual() {
		return historico.get(alvo);
	}

	private void avaliar(String titular, int nota) {
		usuario = titular;
		when(portaria.compareceu(jazz, titular)).thenReturn(true);
		alvo = comunidade.avaliar(jazz, nota, "Minha experiência").identificador().orElseThrow();
	}

	private void duasNotas() {
		avaliar("Ana", 3);
		avaliar("Bruno", 5);
		assertEquals(4, media());
	}

	private double media() {
		return Publicacao.mediaPublica(jazz, historico.values()).orElseThrow();
	}

	private void denunciar() {
		usuario = "Bruno";
		denuncia = moderacao.denunciar(alvo, "conteúdo ofensivo");
	}

	private void decidir(DecisaoModeracao.Acao acao, String motivo) {
		usuario = "Lia";
		moderacao.decidir(caso, acao, motivo);
	}

	private void negarAvaliacao(String titular) {
		usuario = titular;
		assertThrows(IllegalStateException.class, () -> comunidade.avaliar(jazz, 3, "Minha experiência"));
	}

	private void conferirDecisao(DecisaoModeracao.Acao acao, String motivo) {
		var registro = atual().historico().getLast();
		assertEquals(acao, registro.acao());
		assertEquals("Lia", registro.responsavel());
		assertEquals(motivo, registro.motivo());
		assertEquals(Optional.of(caso), registro.denuncia());
		assertEquals(Optional.of(acao), denuncia.decisao());
	}

	private void configurarRepositorios() {
		when(posts.incluir(any())).thenAnswer(i -> {
			Publicacao p = i.getArgument(0);
			var id = new PublicacaoIdentificador("P" + (historico.size() + 1));
			var salvo = new Publicacao(Optional.of(id), p.evento(), p.autor(), p.tipo(), p.texto(), p.respostaA(),
					p.nota(), p.oficial(), p.presencaRevertida(), p.historico());
			historico.put(id, salvo);
			return salvo;
		});
		when(posts.buscarPorIdentificador(any())).thenAnswer(i -> historico.get((PublicacaoIdentificador)i.getArgument(0)));
		when(posts.buscarAvaliacao(any(), anyString())).thenAnswer(i -> historico.values().stream()
				.filter(p -> p.tipo() == Publicacao.Tipo.AVALIACAO && p.evento().equals(i.getArgument(0))
						&& p.autor().equals(i.getArgument(1))).findFirst());
		doAnswer(i -> {
			Publicacao p = i.getArgument(0);
			historico.put(p.identificador().orElseThrow(), p);
			return null;
		}).when(posts).alterar(any());
		when(casos.incluir(any())).thenAnswer(i -> {
			Denuncia d = i.getArgument(0);
			return new Denuncia(Optional.of(caso), d.publicacao(), d.denunciante(), d.motivo(), d.recebidaEm(), d.decisao());
		});
		when(casos.buscarPorIdentificador(caso)).thenAnswer(i -> denuncia);
		doAnswer(i -> {
			denuncia = i.getArgument(1);
			Publicacao p = i.getArgument(2);
			historico.put(p.identificador().orElseThrow(), p);
			return null;
		}).when(casos).registrarDecisao(any(), any(), any());
	}

	@Dado("que Jazz e Rock são eventos distintos")
	public void prepararEventos() {
		configurarRepositorios();
		when(seguranca.getUsuario()).thenAnswer(i -> usuario);
	}

	@Dado("que Ana publicou uma pergunta na conversa do Jazz")
	public void publicarPergunta() {
		pergunta();
	}

	@Quando("Ana corrige o texto da pergunta")
	public void corrigirPergunta() {
		comunidade.editar(alvo, "Qual o horário de abertura?");
	}

	@Então("a conversa do Jazz exibe o texto atualizado com Ana como autora")
	public void conferirEdicao() {
		assertEquals("Qual o horário de abertura?", atual().texto());
		assertEquals("Ana", atual().autor());
		assertEquals(jazz, atual().evento());
	}

	@Dado("que Ana publicou uma pergunta visível no Jazz")
	public void perguntaVisivel() {
		pergunta();
		assertTrue(atual().visivel());
	}

	@Quando("Bruno responde à pergunta como usuário identificado")
	public void responder() {
		usuario = "Bruno";
		resposta = comunidade.responder(alvo, "Às 16h", false);
	}

	@Então("a resposta aparece na conversa da pergunta no Jazz com Bruno como autor")
	public void conferirResposta() {
		assertEquals(Optional.of(alvo), resposta.respostaA());
		assertEquals(jazz, resposta.evento());
		assertEquals("Bruno", resposta.autor());
		assertFalse(resposta.oficial());
	}

	@Dado("que Lia integra a equipe autorizada do Jazz")
	public void equipeAutorizada() {
		pergunta();
		when(equipe.integraEquipe("Lia", jazz)).thenReturn(true);
	}

	@Quando("Lia publica uma resposta oficial na conversa do Jazz")
	public void responderOficialmente() {
		usuario = "Lia";
		resposta = comunidade.responder(alvo, "Às 16h", true);
	}

	@Então("a resposta de Lia aparece com a identificação oficial")
	public void conferirOficial() {
		assertTrue(resposta.oficial());
		assertEquals("Lia", resposta.autor());
	}

	@Dado("que Rui integra somente a equipe do Rock")
	public void equipeDeOutroEvento() {
		pergunta();
		when(equipe.integraEquipe("Rui", rock)).thenReturn(true);
	}

	@Quando("Rui tenta marcar sua resposta no Jazz como oficial")
	public void tentarRespostaOficial() {
		usuario = "Rui";
		assertThrows(NaoAutorizadoExcecao.class, () -> comunidade.responder(alvo, "Às 16h", true));
	}

	@Então("a conversa do Jazz não exibe resposta oficial de Rui")
	public void conferirSemOficial() {
		assertTrue(historico.values().stream().noneMatch(Publicacao::oficial));
	}

	@Dado("que há check-in registrado e não revertido no ingresso de Ana para o Jazz")
	public void presencaConfirmada() {
		when(portaria.compareceu(jazz, "Ana")).thenReturn(true);
	}

	@Quando("Ana publica uma avaliação do Jazz")
	public void avaliarJazz() {
		alvo = comunidade.avaliar(jazz, 3, "Minha experiência").identificador().orElseThrow();
	}

	@Então("a avaliação de Ana é publicada no Jazz")
	public void conferirPublicacao() {
		assertTrue(atual().visivel());
		assertEquals(jazz, atual().evento());
		assertEquals("Ana", atual().autor());
		assertEquals(Optional.of(3), atual().nota());
	}

	@Dado("que Ana possui ingresso para o Jazz e não fez check-in")
	public void titularAusente() {
		when(portaria.compareceu(jazz, "Ana")).thenReturn(false);
	}

	@Quando("Ana tenta publicar uma avaliação do Jazz")
	public void tentarAvaliarComoAna() {
		negarAvaliacao("Ana");
	}

	@Então("nenhuma avaliação de Ana é publicada no Jazz")
	public void conferirAnaAusente() {
		verify(portaria).compareceu(jazz, "Ana");
		assertTrue(historico.isEmpty());
	}

	@Dado("que o único check-in de Ana no Jazz foi revertido pela portaria")
	public void reversaoAntesDeAvaliar() {
		when(portaria.compareceu(jazz, "Ana")).thenReturn(false);
	}

	@Dado("que Ana e Bruno fizeram check-in no Jazz e publicaram as únicas avaliações do evento, com notas 3 e 5 respectivamente")
	public void publicarDuasAvaliacoes() {
		duasNotas();
	}

	@Quando("a portaria reverte o check-in de Ana no Jazz")
	public void reverterEntrada() {
		comunidade.registrarReversaoDeCheckin(jazz, "Ana");
	}

	@Então("a página do Jazz exibe apenas a avaliação de Bruno")
	public void conferirPagina() {
		assertEquals(List.of("Bruno"), historico.values().stream().filter(Publicacao::visivel).map(Publicacao::autor).toList());
	}

	@Então("a média pública passa de 4 para 5")
	public void conferirMediaReversao() {
		assertEquals(5, media());
	}

	@Então("a avaliação original de Ana permanece no histórico com sua nota e seu comentário")
	public void conferirHistorico() {
		var original = posts.buscarAvaliacao(jazz, "Ana").orElseThrow();
		assertFalse(original.visivel());
		assertEquals(Optional.of(3), original.nota());
		assertEquals("Minha experiência", original.texto());
	}

	@Dado("que Ana fez check-in somente no Rock")
	public void presencaNoRock() {
		when(portaria.compareceu(rock, "Ana")).thenReturn(true);
	}

	@Dado("que Bruno comprou para Ana o ingresso usado por ela no Jazz e Bruno não tem check-in nesse evento")
	public void compradorDiferente() {
		when(portaria.compareceu(jazz, "Ana")).thenReturn(true);
		when(portaria.compareceu(jazz, "Bruno")).thenReturn(false);
	}

	@Quando("Bruno tenta publicar sua avaliação do Jazz")
	public void tentarComoComprador() {
		negarAvaliacao("Bruno");
	}

	@Então("nenhuma avaliação de Bruno é publicada no Jazz")
	public void conferirCompradorAusente() {
		verify(portaria).compareceu(jazz, "Bruno");
		assertTrue(historico.isEmpty());
	}

	@Dado("que Ana tem dois ingressos com check-in no Jazz e já publicou uma avaliação do evento")
	public void avaliacaoExistente() {
		avaliar("Ana", 3);
	}

	@Quando("Ana tenta criar uma segunda avaliação usando o outro ingresso")
	public void repetirAvaliacao() {
		assertThrows(IllegalStateException.class, () -> comunidade.avaliar(jazz, 5, "Outra avaliação"));
	}

	@Então("o Jazz continua com uma única avaliação de Ana")
	public void conferirUnicidade() {
		assertEquals(1, historico.size());
		assertEquals(Optional.of(3), atual().nota());
	}

	@Dado("que há um comentário público de Ana no Jazz")
	public void criarComentario() {
		alvo = comunidade.comentar(jazz, "Comentário").identificador().orElseThrow();
	}

	@Quando("Bruno denuncia o comentário pelo motivo conteúdo ofensivo")
	public void denunciarComentario() {
		denunciar();
	}

	@Então("a denúncia identifica o comentário e o motivo, fica disponível para análise e o comentário continua visível")
	public void conferirDenuncia() {
		assertEquals(alvo, denuncia.publicacao());
		assertEquals("conteúdo ofensivo", denuncia.motivo());
		assertTrue(denuncia.decisao().isEmpty());
		assertTrue(atual().visivel());
	}

	@Dado("que Lia é moderadora do Jazz e há uma denúncia sobre um comentário público do evento")
	public void comentarioDenunciado() {
		criarComentario();
		denunciar();
		when(equipe.integraEquipe("Lia", jazz)).thenReturn(true);
	}

	@Quando("Lia oculta o comentário pelo motivo ofensa pessoal")
	public void ocultarComentario() {
		decidir(DecisaoModeracao.Acao.OCULTAR, "ofensa pessoal");
	}

	@Então("o comentário sai da consulta pública e o histórico preserva o conteúdo, a ação, Lia e o motivo")
	public void conferirOcultacao() {
		assertFalse(atual().visivel());
		assertEquals("Comentário", atual().texto());
		conferirDecisao(DecisaoModeracao.Acao.OCULTAR, "ofensa pessoal");
	}

	@Dado("que Ana publicou uma avaliação no Jazz")
	public void avaliacaoPublicada() {
		avaliar("Ana", 3);
	}

	@Então("nem Bruno, nem a própria Ana, nem o organizador conseguem denunciá-la")
	public void conferirAvaliacaoNaoDenunciavel() {
		for (var denunciante : List.of("Bruno", "Ana", "Organizador")) {
			usuario = denunciante;
			when(seguranca.possuiAutorizacao("ADMINISTRADOR")).thenReturn(denunciante.equals("Organizador"));
			var erro = assertThrows(NaoAutorizadoExcecao.class, () -> moderacao.denunciar(alvo, "Motivo"));
			assertEquals(DenunciaServico.AVALIACAO_NAO_DENUNCIAVEL, erro.getMessage());
		}
		verify(casos, never()).incluir(any());
		assertTrue(atual().visivel());
	}

	@Quando("o organizador responde à avaliação de Ana")
	public void responderAvaliacao() {
		usuario = "Organizador";
		when(seguranca.possuiAutorizacao("ADMINISTRADOR")).thenReturn(true);
		resposta = comunidade.responder(alvo, "Obrigado pela visita!", false);
	}

	@Então("a resposta do organizador fica vinculada à avaliação")
	public void conferirRespostaAvaliacao() {
		assertEquals(Optional.of(alvo), resposta.respostaA());
		assertEquals(Publicacao.Tipo.RESPOSTA, resposta.tipo());
	}

	@Quando("Rui tenta ocultar a avaliação de Ana no Jazz")
	public void ruiTentaOcultarAvaliacao() {
		usuario = "Rui";
		when(equipe.integraEquipe("Rui", rock)).thenReturn(true);
		assertThrows(NaoAutorizadoExcecao.class,
				() -> comunidade.moderarAvaliacao(alvo, DecisaoModeracao.Acao.OCULTAR, "ofensa"));
	}

	@Então("a avaliação de Ana continua pública e sem decisões")
	public void conferirAvaliacaoIntacta() {
		assertTrue(atual().visivel());
		assertTrue(atual().historico().isEmpty());
	}

	private void moderarAvaliacao(DecisaoModeracao.Acao acao, String motivo) {
		usuario = "Lia";
		comunidade.moderarAvaliacao(alvo, acao, motivo);
	}

	private void conferirModeracaoDireta(DecisaoModeracao.Acao acao, String motivo) {
		var registro = atual().historico().getLast();
		assertEquals(acao, registro.acao());
		assertEquals("Lia", registro.responsavel());
		assertEquals(motivo, registro.motivo());
		assertEquals(Optional.empty(), registro.denuncia());
	}

	@Dado("que Rui modera apenas o Rock e há uma denúncia no Jazz")
	public void denunciaNoJazz() {
		criarComentario();
		denunciar();
		when(equipe.integraEquipe("Rui", rock)).thenReturn(true);
	}

	@Quando("Rui tenta ocultar a publicação denunciada no Jazz")
	public void tentarModerarOutroEvento() {
		usuario = "Rui";
		assertThrows(NaoAutorizadoExcecao.class, () -> moderacao.decidir(caso, DecisaoModeracao.Acao.OCULTAR, "ofensa"));
	}

	@Então("a publicação continua visível e a denúncia aguarda decisão da equipe do Jazz")
	public void conferirSemDecisao() {
		assertTrue(atual().visivel());
		assertTrue(denuncia.decisao().isEmpty());
		assertTrue(atual().historico().isEmpty());
	}

	@Dado("que o Jazz tem duas avaliações visíveis de notas 3 e 5")
	public void duasNotasVisiveis() {
		duasNotas();
		when(equipe.integraEquipe("Lia", jazz)).thenReturn(true);
	}

	@Quando("a moderação oculta a avaliação de nota 5")
	public void ocultarNotaCinco() {
		moderarAvaliacao(DecisaoModeracao.Acao.OCULTAR, "ofensa");
		assertFalse(atual().visivel());
		conferirModeracaoDireta(DecisaoModeracao.Acao.OCULTAR, "ofensa");
	}

	@Então("a média pública do Jazz passa de 4 para 3")
	public void conferirMediaTres() {
		assertEquals(3, media());
	}

	@Dado("que o Jazz tem uma avaliação visível de nota 3 e uma oculta de nota 5")
	public void umaNotaOculta() {
		duasNotasVisiveis();
		ocultarNotaCinco();
		assertEquals(3, media());
	}

	@Quando("a equipe restaura a avaliação de nota 5")
	public void restaurarNota() {
		moderarAvaliacao(DecisaoModeracao.Acao.RESTAURAR, "decisão revista");
	}

	@Então("a avaliação volta a ser pública e a média do Jazz passa a 4 com duas avaliações")
	public void conferirRestauracao() {
		assertTrue(atual().visivel());
		assertEquals(4, media());
		assertEquals(2, historico.size());
		conferirModeracaoDireta(DecisaoModeracao.Acao.RESTAURAR, "decisão revista");
	}

	@Dado("que Ana e Bruno publicaram notas 3 e 5 no Jazz")
	public void notasParaEdicao() {
		duasNotas();
		alvo = posts.buscarAvaliacao(jazz, "Ana").orElseThrow().identificador().orElseThrow();
	}

	@Quando("Ana edita sua nota para 5")
	public void revisarNota() {
		usuario = "Ana";
		comunidade.revisarAvaliacao(alvo, 5, "Revisada");
	}

	@Então("a média passa a 5 e o Jazz continua com duas avaliações")
	public void conferirMediaEditada() {
		assertEquals(5, media());
		assertEquals(2, historico.size());
	}
}
