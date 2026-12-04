package school.cesar.bilhetepass.infraestrutura.vendas.filaespera;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import school.cesar.bilhetepass.dominio.vendas.filaespera.FilaEspera;
import school.cesar.bilhetepass.dominio.vendas.filaespera.FilaEsperaIdentificador;
import school.cesar.bilhetepass.dominio.vendas.filaespera.SituacaoFilaEspera;
import school.cesar.bilhetepass.dominio.vendas.pedido.LoteIdentificador;

@DataJpaTest
class FilaEsperaRepositorioTest {
	private static final LoteIdentificador PISTA = new LoteIdentificador("L1");
	private static final LoteIdentificador VIP = new LoteIdentificador("L2");
	private static final Instant AGORA = Instant.parse("2027-01-10T14:00:00Z");

	@Autowired
	private IFilaEsperaRepositorioJpa repositorioJpa;

	private FilaEsperaRepositorio repositorio;

	@BeforeEach
	void configurar() {
		repositorio = new FilaEsperaRepositorio(repositorioJpa);
	}

	private FilaEspera entrar(String comprador, LoteIdentificador lote, long segundos) {
		return repositorio.incluir(FilaEspera.entrar(comprador, lote, AGORA.plusSeconds(segundos)));
	}

	@Test
	void incluiEBuscaPorIdentificador() {
		var incluida = entrar("ana", PISTA, 0);

		var buscada = repositorio.buscarPorIdentificador(incluida.getIdentificador().orElseThrow());

		assertEquals("ana", buscada.getComprador());
		assertEquals(PISTA, buscada.getLote());
		assertEquals(AGORA, buscada.getEntradaEm());
		assertEquals(SituacaoFilaEspera.AGUARDANDO, buscada.getSituacao());
		assertTrue(buscada.getOfertaVenceEm().isEmpty());
	}

	@Test
	void guardaOfertaEVencimento() {
		var incluida = entrar("ana", PISTA, 0);

		repositorio.alterar(incluida.ofertar(AGORA.plusSeconds(60)));

		var buscada = repositorio.buscarPorIdentificador(incluida.getIdentificador().orElseThrow());
		assertEquals(SituacaoFilaEspera.OFERTADA, buscada.getSituacao());
		assertEquals(Optional.of(AGORA.plusSeconds(60).plus(FilaEspera.OFERTA_PRAZO)), buscada.getOfertaVenceEm());
	}

	@Test
	void excluiEntrada() {
		var identificador = entrar("ana", PISTA, 0).getIdentificador().orElseThrow();

		repositorio.excluir(identificador);

		assertFalse(repositorio.existePorIdentificador(identificador));
	}

	@Test
	void identificadorQueNaoENumericoNaoIdentificaNenhumaEntrada() {
		var identificador = new FilaEsperaIdentificador("abc");

		assertFalse(repositorio.existePorIdentificador(identificador));
		assertThrows(AgregadoInexistenteExcecao.class, () -> repositorio.buscarPorIdentificador(identificador));
	}

	@Test
	void verificaSeCompradorEstaAtivoNaFilaDoLote() {
		var ana = entrar("ana", PISTA, 0);

		assertTrue(repositorio.existeAtivaPorCompradorELote("ana", PISTA));
		assertFalse(repositorio.existeAtivaPorCompradorELote("ana", VIP));
		assertFalse(repositorio.existeAtivaPorCompradorELote("bia", PISTA));

		repositorio.alterar(ana.ofertar(AGORA).recusar());

		assertFalse(repositorio.existeAtivaPorCompradorELote("ana", PISTA));
	}

	@Test
	void entradaOfertadaContinuaAtiva() {
		var ana = entrar("ana", PISTA, 0);

		repositorio.alterar(ana.ofertar(AGORA));

		assertTrue(repositorio.existeAtivaPorCompradorELote("ana", PISTA));
	}

	@Test
	void buscaAPrimeiraAguardandoDoLote() {
		entrar("bia", PISTA, 10);
		entrar("ana", PISTA, 0);
		entrar("caio", VIP, 5);

		assertTrue(repositorio.existeAguardandoPorLote(PISTA));
		assertEquals("ana", repositorio.buscarPrimeiraAguardandoPorLote(PISTA).getComprador());
		assertEquals("caio", repositorio.buscarPrimeiraAguardandoPorLote(VIP).getComprador());
	}

	@Test
	void primeiraAguardandoIgnoraQuemJaRecebeuOferta() {
		var ana = entrar("ana", PISTA, 0);
		entrar("bia", PISTA, 10);

		repositorio.alterar(ana.ofertar(AGORA));

		assertEquals("bia", repositorio.buscarPrimeiraAguardandoPorLote(PISTA).getComprador());
	}

	@Test
	void naoHaAguardandoQuandoTodosReceberamOferta() {
		var ana = entrar("ana", PISTA, 0);
		repositorio.alterar(ana.ofertar(AGORA));

		assertFalse(repositorio.existeAguardandoPorLote(PISTA));
		assertThrows(AgregadoInexistenteExcecao.class, () -> repositorio.buscarPrimeiraAguardandoPorLote(PISTA));
	}

	@Test
	void contaEntradasAtivasAnteriores() {
		entrar("ana", PISTA, 0);
		var bia = entrar("bia", PISTA, 10);
		var caio = entrar("caio", PISTA, 20);
		entrar("dani", VIP, 5);

		assertEquals(1, repositorio.contarAtivasAnteriores(bia));
		assertEquals(2, repositorio.contarAtivasAnteriores(caio));
	}

	@Test
	void entradaEncerradaNaoContaComoAnterior() {
		var ana = entrar("ana", PISTA, 0);
		var bia = entrar("bia", PISTA, 10);

		repositorio.alterar(ana.ofertar(AGORA).recusar());

		assertEquals(0, repositorio.contarAtivasAnteriores(bia));
	}

	@Test
	void listaOfertasVencidas() {
		var ana = entrar("ana", PISTA, 0);
		var bia = entrar("bia", PISTA, 10);
		entrar("caio", PISTA, 20);
		repositorio.alterar(ana.ofertar(AGORA));
		repositorio.alterar(bia.ofertar(AGORA.plusSeconds(600)));

		var vencimentoDeAna = AGORA.plus(FilaEspera.OFERTA_PRAZO);

		assertTrue(repositorio.listarOfertasVencidas(vencimentoDeAna.minusMillis(1)).isEmpty());
		assertEquals(java.util.List.of(ana.getIdentificador().orElseThrow()),
				repositorio.listarOfertasVencidas(vencimentoDeAna));
		assertEquals(2, repositorio.listarOfertasVencidas(vencimentoDeAna.plusSeconds(600)).size());
	}

	@Test
	void contaApenasOfertasAtivasDoLote() {
		var ana = entrar("ana", PISTA, 0);
		var bia = entrar("bia", PISTA, 10);
		entrar("caio", PISTA, 20);
		var dani = entrar("dani", VIP, 5);

		repositorio.alterar(ana.ofertar(AGORA));
		repositorio.alterar(bia.ofertar(AGORA));
		repositorio.alterar(dani.ofertar(AGORA));

		assertEquals(2, repositorio.contarOfertasAtivasPorLote(PISTA));
		assertEquals(1, repositorio.contarOfertasAtivasPorLote(VIP));

		repositorio.alterar(ana.ofertar(AGORA).recusar());

		assertEquals(1, repositorio.contarOfertasAtivasPorLote(PISTA));
	}
}
