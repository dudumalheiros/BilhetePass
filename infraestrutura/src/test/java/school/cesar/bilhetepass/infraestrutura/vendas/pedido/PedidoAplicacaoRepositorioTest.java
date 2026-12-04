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

import school.cesar.bilhetepass.aplicacao.vendas.pedido.PedidoConsulta;
import school.cesar.bilhetepass.aplicacao.vendas.pedido.PedidoOrdenacao;
import school.cesar.bilhetepass.dominio.eventos.evento.CategoriaEvento;
import school.cesar.bilhetepass.dominio.eventos.evento.ClassificacaoEtaria;
import school.cesar.bilhetepass.dominio.eventos.evento.Evento;
import school.cesar.bilhetepass.dominio.eventos.evento.LocalIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.Dinheiro;
import school.cesar.bilhetepass.dominio.vendas.pedido.EventoIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.LoteIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.Pedido;
import school.cesar.bilhetepass.dominio.vendas.pedido.PedidoIngresso;
import school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoPedido;
import school.cesar.bilhetepass.infraestrutura.eventos.evento.EventoRepositorio;
import school.cesar.bilhetepass.infraestrutura.eventos.evento.IEventoRepositorioJpa;

@DataJpaTest
class PedidoAplicacaoRepositorioTest {
	private static final Instant CRIADO_EM = Instant.parse("2027-01-10T14:00:00Z");
	private static final LoteIdentificador PISTA = new LoteIdentificador("L1");

	@Autowired
	private IPedidoRepositorioJpa repositorioJpa;

	@Autowired
	private IEventoRepositorioJpa eventoRepositorioJpa;

	private PedidoRepositorio repositorio;
	private PedidoAplicacaoRepositorio aplicacaoRepositorio;

	@BeforeEach
	void configurar() {
		repositorio = new PedidoRepositorio(repositorioJpa);
		aplicacaoRepositorio = new PedidoAplicacaoRepositorio(repositorioJpa);

		var inicio = LocalDateTime.parse("2027-03-15T20:00");
		var eventoRepositorio = new EventoRepositorio(eventoRepositorioJpa);
		for (var evento : List.of("E1", "E2")) {
			eventoRepositorio.incluir(new Evento(
					new school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador(evento),
					"Evento " + evento, "Descrição", CategoriaEvento.SHOW, ClassificacaoEtaria.LIVRE,
					new LocalIdentificador("L1"), inicio, inicio.plusHours(3), Optional.empty(), Optional.empty(),
					Optional.empty()));
		}
	}

	private Pedido incluir(String comprador, String evento, int quantidade) {
		var ingressos = java.util.stream.IntStream.range(0, quantidade)
				.mapToObj(i -> new PedidoIngresso(PISTA, Optional.empty(), new Dinheiro(new BigDecimal("100.00")),
						Optional.empty(), Optional.empty()))
				.toList();
		return repositorio.incluir(Pedido.reservar(comprador, new EventoIdentificador(evento), ingressos, CRIADO_EM));
	}

	private static PedidoConsulta consulta(Optional<String> comprador, Optional<String> evento,
			Optional<SituacaoPedido> situacao) {
		return new PedidoConsulta(Optional.of(PedidoOrdenacao.IDENTIFICADOR), Optional.empty(), Optional.empty(),
				Optional.empty(), comprador, evento, situacao);
	}

	@Test
	void projetaQuantidadeETotalDoPedido() {
		incluir("ana", "E1", 3);

		var resultado = aplicacaoRepositorio
				.pesquisar(consulta(Optional.of("ana"), Optional.empty(), Optional.empty()));

		assertEquals(1, resultado.getTotal());
		var projecao = resultado.getProjecoes().getFirst();
		assertEquals("ana", projecao.getComprador());
		assertEquals("Evento E1", projecao.getEventoNome());
		assertEquals(3, projecao.getQuantidade());
		assertEquals(0, new BigDecimal("300.00").compareTo(projecao.getTotal()));
		assertEquals(SituacaoPedido.AGUARDANDO_PAGAMENTO, projecao.getSituacao());
		assertTrue(projecao.getFormaPagamento().isEmpty());
	}

	@Test
	void filtraPorCompradorEventoESituacao() {
		incluir("ana", "E1", 1);
		incluir("ana", "E2", 1);
		incluir("bia", "E1", 1);

		assertEquals(2, aplicacaoRepositorio
				.pesquisar(consulta(Optional.of("ana"), Optional.empty(), Optional.empty())).getTotal());
		assertEquals(2, aplicacaoRepositorio
				.pesquisar(consulta(Optional.empty(), Optional.of("E1"), Optional.empty())).getTotal());
		assertEquals(1, aplicacaoRepositorio
				.pesquisar(consulta(Optional.of("ana"), Optional.of("E2"), Optional.empty())).getTotal());
		assertEquals(0, aplicacaoRepositorio.pesquisar(
				consulta(Optional.empty(), Optional.empty(), Optional.of(SituacaoPedido.APROVADO))).getTotal());
		assertEquals(3, aplicacaoRepositorio
				.pesquisar(consulta(Optional.empty(), Optional.empty(), Optional.empty())).getTotal());
	}

	@Test
	void descontaOCupomDoTotal() {
		var pedido = incluir("ana", "E1", 2);
		var comDesconto = new Pedido(pedido.getIdentificador(), "ana", pedido.getEvento(), pedido.getIngressos(),
				Optional.empty(), new Dinheiro(new BigDecimal("20.00")), CRIADO_EM, SituacaoPedido.AGUARDANDO_PAGAMENTO,
				Optional.empty(), false);
		repositorio.alterar(comDesconto);

		var projecao = aplicacaoRepositorio
				.pesquisar(consulta(Optional.of("ana"), Optional.empty(), Optional.empty())).getProjecoes().getFirst();

		assertEquals(0, new BigDecimal("180.00").compareTo(projecao.getTotal()));
	}
}
