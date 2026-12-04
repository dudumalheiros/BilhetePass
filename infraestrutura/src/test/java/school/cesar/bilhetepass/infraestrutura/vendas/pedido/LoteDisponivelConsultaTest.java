package school.cesar.bilhetepass.infraestrutura.vendas.pedido;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import school.cesar.bilhetepass.dominio.eventos.evento.CategoriaEvento;
import school.cesar.bilhetepass.dominio.eventos.evento.ClassificacaoEtaria;
import school.cesar.bilhetepass.dominio.eventos.evento.Evento;
import school.cesar.bilhetepass.dominio.eventos.evento.Lote;
import school.cesar.bilhetepass.dominio.eventos.evento.LocalIdentificador;
import school.cesar.bilhetepass.dominio.eventos.evento.Periodo;
import school.cesar.bilhetepass.dominio.vendas.filaespera.FilaEspera;
import school.cesar.bilhetepass.dominio.vendas.pedido.Dinheiro;
import school.cesar.bilhetepass.dominio.vendas.pedido.EventoIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.LoteIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.Pedido;
import school.cesar.bilhetepass.dominio.vendas.pedido.PedidoIngresso;
import school.cesar.bilhetepass.infraestrutura.eventos.evento.EventoRepositorio;
import school.cesar.bilhetepass.infraestrutura.eventos.evento.IEventoRepositorioJpa;
import school.cesar.bilhetepass.infraestrutura.vendas.filaespera.FilaEsperaRepositorio;
import school.cesar.bilhetepass.infraestrutura.vendas.filaespera.IFilaEsperaRepositorioJpa;

@DataJpaTest
class LoteDisponivelConsultaTest {
	private static final ZoneId FUSO = ZoneId.systemDefault();
	private static final Instant AGORA = LocalDateTime.parse("2027-01-10T14:00").atZone(FUSO).toInstant();
	private static final LoteIdentificador PISTA = new LoteIdentificador("L1A");

	@Autowired
	private IEventoRepositorioJpa eventoRepositorioJpa;
	@Autowired
	private IPedidoRepositorioJpa pedidoRepositorioJpa;
	@Autowired
	private IFilaEsperaRepositorioJpa filaRepositorioJpa;

	private LoteDisponivelConsulta consulta;

	@BeforeEach
	void configurar() {
		var inicio = LocalDateTime.parse("2027-03-15T20:00");
		var lote = new Lote(new school.cesar.bilhetepass.dominio.eventos.evento.LoteIdentificador("L1A"), "Pista", 5,
				new school.cesar.bilhetepass.dominio.Dinheiro(new BigDecimal("80.00")),
				new Periodo(LocalDateTime.parse("2027-01-01T00:00"), LocalDateTime.parse("2027-03-14T23:59")));
		new EventoRepositorio(eventoRepositorioJpa).incluir(new Evento(
				new school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador("E1"), "Rock", "Descrição",
				CategoriaEvento.SHOW, ClassificacaoEtaria.LIVRE, new LocalIdentificador("L1"), inicio,
				inicio.plusHours(3), Optional.empty(), Optional.of(List.of(lote)), Optional.empty()));

		consulta = new LoteDisponivelConsulta(eventoRepositorioJpa, new PedidoRepositorio(pedidoRepositorioJpa),
				new OfertaFilaConsulta(filaRepositorioJpa), Clock.fixed(AGORA, FUSO));
	}

	@Test
	void descontaPedidosEOfertasDoSaldoLivre() {
		var ingressos = List.of(new PedidoIngresso(PISTA, Optional.empty(), new Dinheiro(new BigDecimal("80.00")),
				Optional.empty(), Optional.empty()),
				new PedidoIngresso(PISTA, Optional.empty(), new Dinheiro(new BigDecimal("80.00")), Optional.empty(),
						Optional.empty()));
		new PedidoRepositorio(pedidoRepositorioJpa)
				.incluir(Pedido.reservar("ana", new EventoIdentificador("E1"), ingressos, AGORA));
		var fila = new FilaEsperaRepositorio(filaRepositorioJpa);
		var entrada = fila.incluir(FilaEspera.entrar("bia", PISTA, AGORA));
		fila.alterar(entrada.ofertar(AGORA));

		var lotes = consulta.listarPorEvento("E1");

		assertEquals(1, lotes.size());
		var disponivel = lotes.getFirst();
		assertEquals("Pista", disponivel.nome());
		assertEquals(5, disponivel.quantidade());
		assertEquals(2, disponivel.livres());
		assertTrue(disponivel.vigente());
		assertFalse(disponivel.isEsgotado());
	}

	@Test
	void foraDaVigenciaOLoteNaoEhVigente() {
		var antes = new LoteDisponivelConsulta(eventoRepositorioJpa, new PedidoRepositorio(pedidoRepositorioJpa),
				new OfertaFilaConsulta(filaRepositorioJpa),
				Clock.fixed(LocalDateTime.parse("2026-12-31T23:00").atZone(FUSO).toInstant(), FUSO));

		assertFalse(antes.listarPorEvento("E1").getFirst().vigente());
	}

	@Test
	void eventoInexistenteEhRejeitado() {
		assertThrows(NoSuchElementException.class, () -> consulta.listarPorEvento("E9"));
	}
}
