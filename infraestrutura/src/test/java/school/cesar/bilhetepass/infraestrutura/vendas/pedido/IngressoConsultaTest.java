package school.cesar.bilhetepass.infraestrutura.vendas.pedido;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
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
import school.cesar.bilhetepass.dominio.vendas.pedido.Dinheiro;
import school.cesar.bilhetepass.dominio.vendas.pedido.Email;
import school.cesar.bilhetepass.dominio.vendas.pedido.EventoIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.LoteIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.Pedido;
import school.cesar.bilhetepass.dominio.vendas.pedido.PedidoIngresso;
import school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoIngresso;
import school.cesar.bilhetepass.dominio.vendas.pedido.Titular;
import school.cesar.bilhetepass.infraestrutura.eventos.evento.EventoRepositorio;
import school.cesar.bilhetepass.infraestrutura.eventos.evento.IEventoRepositorioJpa;

@DataJpaTest
class IngressoConsultaTest {
	private static final Instant CRIADO_EM = Instant.parse("2027-01-10T14:00:00Z");

	@Autowired
	private IPedidoRepositorioJpa repositorioJpa;
	@Autowired
	private IEventoRepositorioJpa eventoRepositorioJpa;

	private IngressoConsulta consulta;

	@BeforeEach
	void configurar() {
		var inicio = LocalDateTime.parse("2027-03-15T20:00");
		var lote = new Lote(new school.cesar.bilhetepass.dominio.eventos.evento.LoteIdentificador("L1A"), "Pista", 10,
				new school.cesar.bilhetepass.dominio.Dinheiro(new BigDecimal("80.00")),
				new Periodo(LocalDateTime.parse("2027-01-01T00:00"), LocalDateTime.parse("2027-03-14T23:59")));
		new EventoRepositorio(eventoRepositorioJpa).incluir(new Evento(
				new school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador("E1"), "Rock", "Descrição",
				CategoriaEvento.SHOW, ClassificacaoEtaria.LIVRE, new LocalIdentificador("L1"), inicio,
				inicio.plusHours(3), Optional.empty(), Optional.of(List.of(lote)), Optional.empty()));

		var repositorio = new PedidoRepositorio(repositorioJpa);
		var ingressos = List.of(
				new PedidoIngresso(new LoteIdentificador("L1A"), Optional.empty(), new Dinheiro(new BigDecimal("80.00")),
						Optional.of(new Titular("Lucas Silva", new Email("lucas@exemplo.com"))), Optional.empty()),
				new PedidoIngresso(new LoteIdentificador("L1A"), Optional.empty(), new Dinheiro(new BigDecimal("80.00")),
						Optional.of(new Titular("Ana Souza", new Email("ana@exemplo.com"))), Optional.empty()));
		var pedido = repositorio.incluir(Pedido.reservar("ana", new EventoIdentificador("E1"), ingressos, CRIADO_EM));
		repositorio.alterar(pedido.pagarComCartao(CRIADO_EM.plusSeconds(60)).aprovarPagamento(CRIADO_EM.plusSeconds(90)));
		consulta = new IngressoConsulta(repositorioJpa);
	}

	@Test
	void ocompradorVeTodosOsIngressosDoPedido() {
		var ingressos = consulta.listarDoUsuario("ana", Optional.empty());

		assertEquals(2, ingressos.size());
		assertEquals(List.of(1, 2), ingressos.stream().map(i -> i.ingresso()).toList());
		assertEquals("Rock", ingressos.getFirst().eventoNome());
		assertEquals("Pista", ingressos.getFirst().loteNome());
		assertEquals(SituacaoIngresso.VALIDO, ingressos.getFirst().situacao());
		assertTrue(ingressos.getFirst().codigoValidacao().isPresent());
	}

	@Test
	void oTitularVeApenasOProprioIngresso() {
		var ingressos = consulta.listarDoUsuario("lucas", Optional.of("lucas@exemplo.com"));

		assertEquals(1, ingressos.size());
		assertEquals(Optional.of("Lucas Silva"), ingressos.getFirst().titularNome());
		assertEquals(1, ingressos.getFirst().ingresso());
	}

	@Test
	void umTerceiroNaoVeIngressos() {
		assertTrue(consulta.listarDoUsuario("carlos", Optional.of("carlos@exemplo.com")).isEmpty());
		assertTrue(consulta.listarDoUsuario("carlos", Optional.empty()).isEmpty());
	}

	@Test
	void aEquipeVeOsIngressosDoEventoSemOCodigo() {
		var ingressos = consulta.listarDoEvento("E1");

		assertEquals(2, ingressos.size());
		assertTrue(ingressos.stream().allMatch(i -> i.codigoValidacao().isEmpty()));
	}
}
