package school.cesar.bilhetepass.infraestrutura.vendas.filaespera;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import school.cesar.bilhetepass.aplicacao.vendas.filaespera.FilaEsperaConsulta;
import school.cesar.bilhetepass.aplicacao.vendas.filaespera.FilaEsperaOrdenacao;
import school.cesar.bilhetepass.dominio.vendas.filaespera.FilaEspera;
import school.cesar.bilhetepass.dominio.vendas.filaespera.SituacaoFilaEspera;
import school.cesar.bilhetepass.dominio.vendas.pedido.LoteIdentificador;

@DataJpaTest
class FilaEsperaAplicacaoRepositorioTest {
	private static final Instant AGORA = Instant.parse("2027-01-10T14:00:00Z");

	@Autowired
	private IFilaEsperaRepositorioJpa repositorioJpa;

	private FilaEsperaRepositorio repositorio;
	private FilaEsperaAplicacaoRepositorio aplicacaoRepositorio;

	@BeforeEach
	void configurar() {
		repositorio = new FilaEsperaRepositorio(repositorioJpa);
		aplicacaoRepositorio = new FilaEsperaAplicacaoRepositorio(repositorioJpa);
	}

	private FilaEspera entrar(String comprador, String lote) {
		return repositorio.incluir(FilaEspera.entrar(comprador, new LoteIdentificador(lote), AGORA));
	}

	private static FilaEsperaConsulta consulta(Optional<String> comprador, Optional<String> lote,
			Optional<SituacaoFilaEspera> situacao) {
		return new FilaEsperaConsulta(Optional.of(FilaEsperaOrdenacao.IDENTIFICADOR), Optional.empty(),
				Optional.empty(), Optional.empty(), comprador, lote, situacao);
	}

	@Test
	void projetaEntradaEOfertaDaFila() {
		var ana = entrar("ana", "L1");
		repositorio.alterar(ana.ofertar(AGORA.plusSeconds(60)));

		var projecao = aplicacaoRepositorio.pesquisar(consulta(Optional.of("ana"), Optional.empty(), Optional.empty()))
				.getProjecoes().getFirst();

		assertEquals("L1", projecao.getLote());
		assertEquals(SituacaoFilaEspera.OFERTADA, projecao.getSituacao());
		assertTrue(projecao.getOfertaVenceEm().isPresent());
	}

	@Test
	void filtraPorCompradorLoteESituacao() {
		entrar("ana", "L1");
		entrar("ana", "L2");
		entrar("bia", "L1");

		assertEquals(2, aplicacaoRepositorio.pesquisar(consulta(Optional.of("ana"), Optional.empty(), Optional.empty()))
				.getTotal());
		assertEquals(2, aplicacaoRepositorio.pesquisar(consulta(Optional.empty(), Optional.of("L1"), Optional.empty()))
				.getTotal());
		assertEquals(3, aplicacaoRepositorio
				.pesquisar(consulta(Optional.empty(), Optional.empty(), Optional.of(SituacaoFilaEspera.AGUARDANDO)))
				.getTotal());
		assertEquals(0, aplicacaoRepositorio
				.pesquisar(consulta(Optional.empty(), Optional.empty(), Optional.of(SituacaoFilaEspera.ACEITA)))
				.getTotal());
	}
}
