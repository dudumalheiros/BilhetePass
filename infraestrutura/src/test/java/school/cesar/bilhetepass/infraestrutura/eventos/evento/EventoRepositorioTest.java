package school.cesar.bilhetepass.infraestrutura.eventos.evento;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import school.cesar.bilhetepass.dominio.Dinheiro;
import school.cesar.bilhetepass.dominio.eventos.evento.CategoriaEvento;
import school.cesar.bilhetepass.dominio.eventos.evento.ClassificacaoEtaria;
import school.cesar.bilhetepass.dominio.eventos.evento.Cupom;
import school.cesar.bilhetepass.dominio.eventos.evento.CupomCodigo;
import school.cesar.bilhetepass.dominio.eventos.evento.Evento;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;
import school.cesar.bilhetepass.dominio.eventos.evento.LocalIdentificador;
import school.cesar.bilhetepass.dominio.eventos.evento.Lote;
import school.cesar.bilhetepass.dominio.eventos.evento.LoteIdentificador;
import school.cesar.bilhetepass.dominio.eventos.evento.Periodo;
import school.cesar.bilhetepass.dominio.eventos.evento.SituacaoEvento;
import school.cesar.bilhetepass.dominio.eventos.evento.TipoDesconto;

@DataJpaTest
class EventoRepositorioTest {
	private static final LocalDateTime INICIO = LocalDateTime.parse("2027-03-15T20:00");

	private static final EventoIdentificador E1 = new EventoIdentificador("E1");

	@Autowired
	private IEventoRepositorioJpa repositorioJpa;

	private EventoRepositorio repositorio;

	@BeforeEach
	void configurar() {
		repositorio = new EventoRepositorio(repositorioJpa);
	}

	private static Evento criar(String identificador, String nome) {
		return new Evento(new EventoIdentificador(identificador), nome, "Descrição", CategoriaEvento.SHOW,
				ClassificacaoEtaria.LIVRE, new LocalIdentificador("L1"), INICIO, INICIO.plusHours(3),
				Optional.empty(), Optional.empty(),
				Optional.empty());
	}

	private static Lote lote(String identificador, int quantidade, String preco) {
		return new Lote(new LoteIdentificador(identificador), "Pista", quantidade,
				new Dinheiro(new BigDecimal(preco)),
				new Periodo(LocalDateTime.parse("2027-01-01T00:00"), LocalDateTime.parse("2027-03-14T23:59")));
	}

	private static Evento comLotes(Evento evento, List<Lote> lotes) {
		return new Evento(evento.getIdentificador().orElseThrow(), evento.getNome(), evento.getDescricao(),
				evento.getCategoria(), evento.getClassificacaoEtaria(), evento.getLocal(), evento.getInicio(),
				evento.getTermino(), Optional.of(evento.getSituacao()), Optional.of(lotes),
				Optional.of(evento.getCupons()));
	}

	@Test
	void incluiEBuscaPorIdentificador() {
		repositorio.incluir(criar("E1", "Rock in Recife"));

		var evento = repositorio.buscarPorIdentificador(E1);

		assertEquals("Rock in Recife", evento.getNome());
		assertEquals(INICIO, evento.getInicio());
		assertEquals(new LocalIdentificador("L1"), evento.getLocal());
		assertEquals(SituacaoEvento.RASCUNHO, evento.getSituacao());
	}

	@Test
	void buscaPorIdentificadorInexistenteLancaExcecao() {
		assertThrows(AgregadoInexistenteExcecao.class, () -> repositorio.buscarPorIdentificador(E1));
	}

	@Test
	void existePorIdentificador() {
		repositorio.incluir(criar("E1", "Rock in Recife"));

		assertTrue(repositorio.existePorIdentificador(E1));
		assertFalse(repositorio.existePorIdentificador(new EventoIdentificador("E2")));
	}

	@Test
	void persisteOsLotesNaOrdemDaLista() {
		var evento = comLotes(criar("E1", "Rock in Recife"), List.of(lote("L1A", 300, "80.00"),
				lote("L1B", 200, "120.00")));

		repositorio.incluir(evento);

		var lotes = repositorio.buscarPorIdentificador(E1).getLotes();
		assertEquals(2, lotes.size());
		assertEquals(new LoteIdentificador("L1A"), lotes.get(0).getIdentificador().orElseThrow());
		assertEquals(new LoteIdentificador("L1B"), lotes.get(1).getIdentificador().orElseThrow());
		assertEquals(new Dinheiro(new BigDecimal("80.00")), lotes.get(0).getPreco());
		assertEquals(500, repositorio.buscarPorIdentificador(E1).somaDasQuantidadesDosLotes());
	}

	@Test
	void persisteAVigenciaDoLoteEmDuasColunas() {
		repositorio.incluir(comLotes(criar("E1", "Rock in Recife"), List.of(lote("L1A", 100, "80.00"))));

		var vigencia = repositorio.buscarPorIdentificador(E1).getLotes().getFirst().getVigencia();

		assertEquals(new Periodo(LocalDateTime.parse("2027-01-01T00:00"), LocalDateTime.parse("2027-03-14T23:59")), vigencia);
	}

	@Test
	void buscaLotePorIdentificador() {
		repositorio.incluir(comLotes(criar("E1", "Rock in Recife"), List.of(lote("L1A", 100, "80.00"))));

		var lote = repositorio.buscarLotePorIdentificador(new LoteIdentificador("L1A"));

		assertTrue(lote.isPresent());
		assertEquals(100, lote.orElseThrow().getQuantidade());
		assertTrue(repositorio.buscarLotePorIdentificador(new LoteIdentificador("L9Z")).isEmpty());
	}

	@Test
	void persisteCupomDeValorEDePercentual() {
		var vigencia = new Periodo(LocalDateTime.parse("2027-01-01T00:00"), LocalDateTime.parse("2027-03-14T23:59"));
		var porValor = new Cupom(new CupomCodigo("DEZREAIS"), TipoDesconto.VALOR,
				Optional.of(new Dinheiro(new BigDecimal("10.00"))), Optional.empty(), 100, Optional.empty(), vigencia);
		var porPercentual = new Cupom(new CupomCodigo("VINTEPORCENTO"), TipoDesconto.PERCENTUAL, Optional.empty(),
				Optional.of(new BigDecimal("20")), 50, Optional.empty(), vigencia);
		var evento = criar("E1", "Rock in Recife");

		repositorio.incluir(new Evento(evento.getIdentificador().orElseThrow(), evento.getNome(),
				evento.getDescricao(), evento.getCategoria(), evento.getClassificacaoEtaria(), evento.getLocal(),
				evento.getInicio(), evento.getTermino(), Optional.empty(), Optional.empty(),
				Optional.of(List.of(porValor, porPercentual))));

		var cupons = repositorio.buscarPorIdentificador(E1).getCupons();
		assertEquals(2, cupons.size());
		assertEquals(new Dinheiro(new BigDecimal("10.00")),
				cupons.get(0).descontoSobre(new Dinheiro(new BigDecimal("100.00"))));
		assertEquals(new Dinheiro(new BigDecimal("20.00")),
				cupons.get(1).descontoSobre(new Dinheiro(new BigDecimal("100.00"))));
	}

	@Test
	void alteraPreservandoASituacao() {
		repositorio.incluir(comLotes(criar("E1", "Rock in Recife"), List.of(lote("L1A", 100, "80.00"))));
		var evento = repositorio.buscarPorIdentificador(E1);

		repositorio.alterar(evento.publicar(LocalDateTime.parse("2027-01-10T00:00"), 500));

		assertEquals(SituacaoEvento.PUBLICADO, repositorio.buscarPorIdentificador(E1).getSituacao());
	}

	@Test
	void exclui() {
		repositorio.incluir(criar("E1", "Rock in Recife"));

		repositorio.excluir(E1);

		assertFalse(repositorio.existePorIdentificador(E1));
	}

	@Test
	void existePorNomeIgnorandoMaiusculasEOProprioIdentificador() {
		repositorio.incluir(criar("E1", "Rock in Recife"));

		assertTrue(repositorio.existePorNome("ROCK IN RECIFE", Optional.empty()));
		assertFalse(repositorio.existePorNome("Rock in Recife", Optional.of(E1)));
		assertFalse(repositorio.existePorNome("Samba na Praia", Optional.empty()));
	}
}
