package school.cesar.bilhetepass.infraestrutura.eventos.programacaodoevento;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import jakarta.persistence.EntityManager;
import school.cesar.bilhetepass.dominio.eventos.evento.CategoriaEvento;
import school.cesar.bilhetepass.dominio.eventos.evento.ClassificacaoEtaria;
import school.cesar.bilhetepass.dominio.eventos.evento.Evento;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;
import school.cesar.bilhetepass.dominio.eventos.evento.LocalIdentificador;
import school.cesar.bilhetepass.dominio.eventos.programacaodoevento.Apresentacao;
import school.cesar.bilhetepass.dominio.eventos.programacaodoevento.GradeProgramacao;
import school.cesar.bilhetepass.dominio.eventos.programacaodoevento.ProgramacaoDoEvento;
import school.cesar.bilhetepass.infraestrutura.eventos.evento.EventoRepositorio;
import school.cesar.bilhetepass.infraestrutura.eventos.evento.IEventoRepositorioJpa;

@DataJpaTest
class ProgramacaoDoEventoRepositorioTest {
	private static final EventoIdentificador FESTIVAL = new EventoIdentificador("FESTIVAL");
	private static final LocalDateTime DIA = LocalDateTime.parse("2027-03-15T00:00");
	private static final List<String> PALCOS = List.of("Azul", "Verde");

	private static final Apresentacao SOL = atracao("SOL", "Sol", "Azul", 18, 19, false);
	private static final Apresentacao LUA = atracao("LUA", "Lua", "Verde", 20, 21, false);
	private static final Apresentacao SOL_MAIOR = atracao("SOL", "Sol Maior", "Verde", 21, 22, false);

	@Autowired
	private IProgramacaoDoEventoRepositorioJpa repositorioJpa;

	@Autowired
	private IEventoRepositorioJpa eventoRepositorioJpa;

	@Autowired
	private EntityManager entityManager;

	private ProgramacaoDoEventoRepositorio repositorio;

	private Evento festival;

	@BeforeEach
	void configurar() {
		repositorio = new ProgramacaoDoEventoRepositorio(repositorioJpa);
		festival = new EventoRepositorio(eventoRepositorioJpa)
				.incluir(new Evento(FESTIVAL, "Festival", "Descrição", CategoriaEvento.FESTIVAL,
						ClassificacaoEtaria.LIVRE, new LocalIdentificador("L1"), DIA.withHour(16),
						DIA.withHour(23).withMinute(59), Optional.empty(), Optional.empty(), Optional.empty()));
	}

	private static Apresentacao atracao(String codigo, String nome, String palco, int inicio, int fim,
			boolean cancelada) {
		return new Apresentacao(codigo, nome, palco, DIA.withHour(inicio), DIA.withHour(fim), cancelada);
	}

	private static GradeProgramacao grade(Apresentacao... apresentacoes) {
		return new GradeProgramacao(PALCOS, List.of(apresentacoes));
	}

	private void limparContexto() {
		entityManager.flush();
		entityManager.clear();
	}

	private ProgramacaoDoEvento reler() {
		limparContexto();
		return repositorio.buscarPorIdentificador(FESTIVAL);
	}

	private void salvarRascunho(GradeProgramacao grade) {
		var atual = repositorio.existePorIdentificador(FESTIVAL) ? repositorio.buscarPorIdentificador(FESTIVAL)
				: new ProgramacaoDoEvento(FESTIVAL, new GradeProgramacao(List.of(), List.of()), Optional.empty());
		var alterada = atual.salvarRascunho(grade, festival);
		if (repositorio.existePorIdentificador(FESTIVAL)) {
			repositorio.alterar(alterada);
		} else {
			repositorio.incluir(alterada);
		}
		limparContexto();
	}

	private void publicar() {
		repositorio.alterar(repositorio.buscarPorIdentificador(FESTIVAL).publicar(festival));
		limparContexto();
	}

	@Test
	void incluiRascunhoSemVersaoPublicada() {
		salvarRascunho(grade(SOL, LUA));

		var programacao = reler();

		assertEquals(grade(SOL, LUA), programacao.rascunho());
		assertEquals(Optional.empty(), programacao.publicada());
	}

	@Test
	void preservaAOrdemDosPalcosEDasAtracoes() {
		var palcos = List.of("Verde", "Azul");
		salvarRascunho(new GradeProgramacao(palcos, List.of(LUA, SOL)));

		var rascunho = reler().rascunho();

		assertEquals(palcos, rascunho.palcos());
		assertEquals(List.of(SOL, LUA), rascunho.apresentacoes());
	}

	@Test
	void salvarRascunhoDepoisDePublicarPreservaAVersaoPublicada() {
		salvarRascunho(grade(SOL, LUA));
		publicar();

		salvarRascunho(grade(LUA, SOL_MAIOR));
		var programacao = reler();

		assertEquals(List.of(LUA, SOL_MAIOR), programacao.rascunho().apresentacoes());
		assertEquals(List.of(SOL, LUA), programacao.publicada().orElseThrow().apresentacoes());
		assertEquals("Azul", programacao.publicada().orElseThrow().apresentacoes().getFirst().palco());
	}

	@Test
	void republicarSubstituiAGradePublicadaPreservandoOsCodigos() {
		salvarRascunho(grade(SOL, LUA));
		publicar();
		salvarRascunho(grade(LUA, SOL_MAIOR));

		publicar();
		var publicada = reler().publicada().orElseThrow().apresentacoes();

		assertEquals(List.of(LUA, SOL_MAIOR), publicada);
		assertEquals(1, publicada.stream().filter(a -> a.codigo().equals("SOL")).count());
		assertEquals(2, repositorioJpa.count());
	}

	@Test
	void preservaAtracaoCanceladaEONovoUsoDoHorario() {
		salvarRascunho(grade(SOL, LUA));
		publicar();
		var cancelada = atracao("SOL", "Sol Maior", "Verde", 21, 22, true);
		var estrela = atracao("ESTRELA", "Estrela", "Verde", 21, 22, false);
		salvarRascunho(grade(LUA, cancelada, estrela));

		publicar();
		var publicada = reler().publicada().orElseThrow().apresentacoes();

		assertEquals(List.of(LUA, estrela, cancelada), publicada);
		assertTrue(publicada.get(2).cancelada());
		assertFalse(publicada.get(1).cancelada());
	}

	@Test
	void existePorIdentificador() {
		assertFalse(repositorio.existePorIdentificador(FESTIVAL));

		salvarRascunho(grade(SOL));

		assertTrue(repositorio.existePorIdentificador(FESTIVAL));
	}

	@Test
	void buscaPorIdentificadorInexistenteLancaExcecao() {
		assertThrows(AgregadoInexistenteExcecao.class, () -> repositorio.buscarPorIdentificador(FESTIVAL));
	}

	@Test
	void excluiTodasAsVersoes() {
		salvarRascunho(grade(SOL, LUA));
		publicar();

		repositorio.excluir(FESTIVAL);
		limparContexto();

		assertFalse(repositorio.existePorIdentificador(FESTIVAL));
		assertEquals(0, repositorioJpa.count());
	}

	/**
	 * Executa fora da transação do teste para que a substituição use a sua própria
	 * transação: se a gravação da nova versão falha, as versões anteriores não
	 * podem ter sido apagadas.
	 */
	@Test
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	void substituicaoQueFalhaPreservaAsVersoesAnteriores() {
		try {
			repositorio.incluir(new ProgramacaoDoEvento(FESTIVAL, grade(LUA, SOL_MAIOR), Optional.of(grade(SOL, LUA))));
			var atracaoRepetida = new ApresentacaoJpa("LUA", "Lua", "Verde", DIA.withHour(20), DIA.withHour(21), false);
			var invalida = new GradeProgramacaoJpa(FESTIVAL.toString(), TipoGrade.PUBLICADA, PALCOS,
					List.of(atracaoRepetida, atracaoRepetida));
			var rascunho = new GradeProgramacaoJpa(FESTIVAL.toString(), TipoGrade.RASCUNHO, PALCOS, List.of());

			assertThrows(RuntimeException.class,
					() -> repositorioJpa.substituir(FESTIVAL.toString(), List.of(rascunho, invalida)));

			var programacao = repositorio.buscarPorIdentificador(FESTIVAL);
			assertEquals(List.of(LUA, SOL_MAIOR), programacao.rascunho().apresentacoes());
			assertEquals(List.of(SOL, LUA), programacao.publicada().orElseThrow().apresentacoes());
		} finally {
			repositorioJpa.deleteAll();
			eventoRepositorioJpa.deleteAll();
		}
	}
}
