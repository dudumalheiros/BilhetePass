package school.cesar.bilhetepass.dominio.comunicacao.comunicado;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.*;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.pt.*;
import school.cesar.bilhetepass.dominio.comunicacao.comunicado.spi.*;
import school.cesar.bilhetepass.dominio.comunicacao.seguimento.*;
import school.cesar.bilhetepass.dominio.comunicacao.seguimento.spi.ISeguimentoRepositorio;

public class ComunicadoStepDefinitions {
	private static final String EVENTO = "Jazz";
	private final IComunicadoRepositorio comunicados = mock(IComunicadoRepositorio.class);
	private final ISeguimentoRepositorio seguimentos = mock(ISeguimentoRepositorio.class);
	private final IEquipeConsulta equipe = mock(IEquipeConsulta.class);
	private final ICompradoresConsulta compradores = mock(ICompradoresConsulta.class);
	private final ISegurancaServico seguranca = mock(ISegurancaServico.class);
	private final Clock relogio = Clock.fixed(Instant.parse("2027-03-10T18:00:00Z"), ZoneOffset.UTC);
	private final ComunicadoServico servico = new ComunicadoServico(seguranca, comunicados, equipe, compradores,
			seguimentos, relogio);
	private final SeguimentoServico seguir = new SeguimentoServico(seguranca, seguimentos, equipe, relogio);
	private final Map<ComunicadoIdentificador, Comunicado> banco = new LinkedHashMap<>();
	private final List<Seguimento> relacoes = new ArrayList<>();
	private String usuario = "Lia";
	private Comunicado enviado;
	private ComunicadoIdentificador alvo;
	private Throwable falha;
	private boolean configurado;

	private void configurar() {
		if (configurado) {
			return;
		}
		configurado = true;
		when(seguranca.getUsuario()).thenAnswer(i -> usuario);
		when(equipe.integraEquipe(anyString(), anyString())).thenAnswer(i -> i.getArgument(0).equals("Lia"));
		when(equipe.integraAlgumaEquipe(anyString())).thenAnswer(i -> i.getArgument(0).equals("Lia"));
		when(compradores.compradoresDoLote(anyString(), anyString())).thenReturn(List.of());
		when(comunicados.incluir(any())).thenAnswer(i -> {
			Comunicado c = i.getArgument(0);
			var id = new ComunicadoIdentificador("C" + (banco.size() + 1));
			var salvo = new Comunicado(Optional.of(id), c.evento(), c.lote(), c.audiencia(), c.autor(), c.assunto(),
					c.texto(), c.opcoes(), c.votos(), c.destinatarios(), c.enviadoEm());
			banco.put(id, salvo);
			return salvo;
		});
		when(comunicados.buscarPorIdentificador(any())).thenAnswer(i -> banco.get((ComunicadoIdentificador) i.getArgument(0)));
		doAnswer(i -> {
			Comunicado c = i.getArgument(0);
			banco.put(c.identificador().orElseThrow(), c);
			return null;
		}).when(comunicados).alterar(any());
		when(seguimentos.seguidoresDe(anyString())).thenAnswer(i -> relacoes.stream()
				.filter(s -> s.organizador().equals(i.getArgument(0))).map(Seguimento::seguidor).toList());
		when(seguimentos.buscarPor(anyString(), anyString())).thenAnswer(i -> relacoes.stream()
				.filter(s -> s.seguidor().equals(i.getArgument(0)) && s.organizador().equals(i.getArgument(1))).findFirst());
		when(seguimentos.incluir(any())).thenAnswer(i -> {
			Seguimento s = i.getArgument(0);
			var salvo = new Seguimento(Optional.of(new SeguimentoIdentificador("S" + (relacoes.size() + 1))),
					s.seguidor(), s.organizador(), s.desde());
			relacoes.add(salvo);
			return salvo;
		});
		doAnswer(i -> {
			relacoes.removeIf(s -> s.identificador().equals(Optional.of(i.getArgument(0))));
			return null;
		}).when(seguimentos).excluir(any());
	}

	private void tentar(Runnable acao) {
		falha = null;
		try {
			acao.run();
		} catch (RuntimeException e) {
			falha = e;
		}
	}

	private void enviarEnquete(List<String> opcoes) {
		usuario = "Lia";
		enviado = servico.enviarPorLote(EVENTO, "Pista", "Qual atração?", "Vote na atração extra", opcoes);
		alvo = enviado.identificador().orElseThrow();
	}

	@Dado("que Lia integra a equipe do evento Jazz")
	public void equipe() {
		configurar();
	}

	@E("que Ana e Bruno compraram ingressos do lote Pista do Jazz")
	public void compradoresDoLote() {
		when(compradores.compradoresDoLote(EVENTO, "Pista")).thenReturn(List.of("Ana", "Bruno"));
	}

	@Quando("Lia envia o comunicado {string} ao lote Pista")
	public void enviarAoLote(String assunto) {
		enviado = servico.enviarPorLote(EVENTO, "Pista", assunto, "Detalhes do comunicado", List.of());
	}

	@Então("Ana e Bruno recebem o comunicado")
	public void conferirDestinatarios() {
		assertTrue(enviado.destinadoA("Ana"));
		assertTrue(enviado.destinadoA("Bruno"));
		assertEquals(2, enviado.destinatarios().size());
	}

	@E("o comunicado registra Lia como autora")
	public void conferirAutora() {
		assertEquals("Lia", enviado.autor());
		assertEquals(Optional.of("Pista"), enviado.lote());
	}

	@Quando("Rui, que não integra a equipe, tenta enviar um comunicado ao lote Pista")
	public void enviarSemEquipe() {
		usuario = "Rui";
		tentar(() -> servico.enviarPorLote(EVENTO, "Pista", "Aviso", "Texto", List.of()));
	}

	@Então("o envio é recusado por falta de autorização")
	public void conferirNaoAutorizado() {
		assertInstanceOf(NaoAutorizadoExcecao.class, falha);
	}

	@Quando("Lia tenta enviar um comunicado ao lote Camarote")
	public void enviarLoteVazio() {
		tentar(() -> servico.enviarPorLote(EVENTO, "Camarote", "Aviso", "Texto", List.of()));
	}

	@Então("o envio é recusado porque o lote não possui compradores")
	public void conferirLoteVazio() {
		assertInstanceOf(IllegalStateException.class, falha);
		assertTrue(banco.isEmpty());
	}

	@Dado("que Ana e Bruno seguem Lia")
	public void seguidores() {
		usuario = "Ana";
		seguir.seguir("Lia");
		usuario = "Bruno";
		seguir.seguir("Lia");
		usuario = "Lia";
	}

	@Quando("Lia envia o comunicado {string} aos seus seguidores")
	public void enviarAosSeguidores(String assunto) {
		enviado = servico.enviarAosSeguidores(EVENTO, assunto, "Detalhes do comunicado", List.of());
	}

	@Quando("Lia tenta enviar um comunicado aos seus seguidores")
	public void enviarSemSeguidores() {
		tentar(() -> servico.enviarAosSeguidores(EVENTO, "Aviso", "Texto", List.of()));
	}

	@Então("o envio é recusado porque não há seguidores")
	public void conferirSemSeguidores() {
		assertInstanceOf(IllegalStateException.class, falha);
	}

	@Dado("que Lia enviou ao lote Pista uma enquete com as opções {string} e {string}")
	public void enquete(String primeira, String segunda) {
		enviarEnquete(List.of(primeira, segunda));
	}

	@E("que Ana votou na opção {string}")
	public void votouJa(String opcao) {
		usuario = "Ana";
		servico.votar(alvo, banco.get(alvo).opcoes().indexOf(opcao));
	}

	@Quando("Ana vota na opção {string}")
	public void votar(String opcao) {
		usuario = "Ana";
		servico.votar(alvo, banco.get(alvo).opcoes().indexOf(opcao));
	}

	@Então("a apuração mostra 1 voto para {string} e nenhum para {string}")
	public void conferirApuracao(String vencedora, String outra) {
		var c = banco.get(alvo);
		assertEquals(1, c.apuracao().get(c.opcoes().indexOf(vencedora)));
		assertEquals(0, c.apuracao().get(c.opcoes().indexOf(outra)));
	}

	@Quando("Ana tenta votar novamente")
	public void votarDeNovo() {
		usuario = "Ana";
		tentar(() -> servico.votar(alvo, 1));
	}

	@Então("o voto é recusado e a apuração continua com 1 voto")
	public void conferirVotoUnico() {
		assertInstanceOf(IllegalStateException.class, falha);
		assertEquals(1, banco.get(alvo).votos().size());
	}

	@Quando("Rui, que não recebeu a enquete, tenta votar")
	public void votarSemReceber() {
		usuario = "Rui";
		tentar(() -> servico.votar(alvo, 0));
	}

	@Então("o voto é recusado e a apuração continua sem votos")
	public void conferirSemVotos() {
		assertInstanceOf(IllegalStateException.class, falha);
		assertTrue(banco.get(alvo).votos().isEmpty());
	}

	@Quando("Lia tenta enviar ao lote Pista uma enquete com a única opção {string}")
	public void enquetePequena(String opcao) {
		tentar(() -> enviarEnquete(List.of(opcao)));
	}

	@Então("o envio é recusado porque a enquete exige de 2 a 5 opções")
	public void conferirOpcoes() {
		assertInstanceOf(IllegalArgumentException.class, falha);
	}

	@Quando("Rui segue o organizador Lia")
	public void seguirLia() {
		usuario = "Rui";
		seguir.seguir("Lia");
	}

	@Dado("que Rui segue o organizador Lia")
	public void ruiSegue() {
		configurarSeNecessario();
		seguirLia();
	}

	private void configurarSeNecessario() {
		configurar();
	}

	@Então("Rui passa a constar entre os seguidores de Lia")
	public void conferirSeguidor() {
		assertEquals(List.of("Rui"), seguimentos.seguidoresDe("Lia"));
	}

	@Quando("Rui tenta seguir o organizador Lia novamente")
	public void seguirDeNovo() {
		usuario = "Rui";
		tentar(() -> seguir.seguir("Lia"));
	}

	@Então("o pedido é recusado porque Rui já segue Lia")
	public void conferirDuplicado() {
		assertInstanceOf(IllegalStateException.class, falha);
		assertEquals(1, relacoes.size());
	}

	@Quando("Rui deixa de seguir o organizador Lia")
	public void deixarDeSeguir() {
		usuario = "Rui";
		seguir.deixarDeSeguir("Lia");
	}

	@Então("Rui não consta mais entre os seguidores de Lia")
	public void conferirRemocao() {
		assertTrue(seguimentos.seguidoresDe("Lia").isEmpty());
	}
}
