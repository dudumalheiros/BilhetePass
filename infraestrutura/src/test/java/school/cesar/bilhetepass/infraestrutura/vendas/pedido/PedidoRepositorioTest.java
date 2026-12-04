package school.cesar.bilhetepass.infraestrutura.vendas.pedido;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import school.cesar.bilhetepass.dominio.vendas.pedido.Dinheiro;
import school.cesar.bilhetepass.dominio.vendas.pedido.CodigoValidacao;
import school.cesar.bilhetepass.dominio.vendas.pedido.CupomCodigo;
import school.cesar.bilhetepass.dominio.vendas.pedido.Email;
import school.cesar.bilhetepass.dominio.vendas.pedido.EventoIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.FormaPagamento;
import school.cesar.bilhetepass.dominio.vendas.pedido.LoteIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.Pedido;
import school.cesar.bilhetepass.dominio.vendas.pedido.PedidoIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.PedidoIngresso;
import school.cesar.bilhetepass.dominio.vendas.pedido.PeriodoEvento;
import school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoIngresso;
import school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoPedido;
import school.cesar.bilhetepass.dominio.vendas.pedido.Titular;

@DataJpaTest
class PedidoRepositorioTest {
	private static final Instant CRIADO_EM = Instant.parse("2027-01-10T14:00:00Z");
	private static final LoteIdentificador PISTA = new LoteIdentificador("L1");
	private static final LoteIdentificador VIP = new LoteIdentificador("L2");

	@Autowired
	private IPedidoRepositorioJpa repositorioJpa;

	private PedidoRepositorio repositorio;

	@BeforeEach
	void configurar() {
		repositorio = new PedidoRepositorio(repositorioJpa);
	}

	private static PedidoIngresso ingresso(LoteIdentificador lote, String preco, Optional<Titular> titular) {
		return new PedidoIngresso(lote, Optional.empty(), new Dinheiro(new BigDecimal(preco)), titular,
				Optional.empty());
	}

	private static Pedido reservar(LoteIdentificador lote, int quantidade) {
		var ingressos = java.util.stream.IntStream.range(0, quantidade).mapToObj(i -> ingresso(lote, "100.00", Optional.empty()))
				.toList();
		return Pedido.reservar("ana", new EventoIdentificador("E1"), ingressos, CRIADO_EM);
	}

	@Test
	void incluiEBuscaPorIdentificador() {
		var titular = new Titular("Lucas Silva", new Email("lucas@exemplo.com"));
		var ingressos = List.of(ingresso(PISTA, "100.00", Optional.of(titular)),
				new PedidoIngresso(VIP, Optional.of("Meia-entrada"), new Dinheiro(new BigDecimal("100.00")),
						Optional.empty(), Optional.empty()));
		var incluido = repositorio.incluir(
				Pedido.reservar("ana", new EventoIdentificador("E1"), ingressos, CRIADO_EM));

		var identificador = incluido.getIdentificador().orElseThrow();
		var buscado = repositorio.buscarPorIdentificador(identificador);

		assertEquals("ana", buscado.getComprador());
		assertEquals(new EventoIdentificador("E1"), buscado.getEvento());
		assertEquals(CRIADO_EM, buscado.getCriadoEm());
		assertEquals(SituacaoPedido.AGUARDANDO_PAGAMENTO, buscado.getSituacao());
		assertEquals(2, buscado.getIngressos().size());
		assertEquals(Optional.of(titular), buscado.getIngressos().get(0).getTitular());
		assertEquals(Optional.of("Meia-entrada"), buscado.getIngressos().get(1).getCategoria());
		assertEquals(new Dinheiro(new BigDecimal("200.00")), buscado.getSubtotal());
	}

	@Test
	void alteraSituacaoEEmiteCodigos() {
		var titular = new Titular("Lucas Silva", new Email("lucas@exemplo.com"));
		var incluido = repositorio.incluir(Pedido.reservar("ana", new EventoIdentificador("E1"),
				List.of(ingresso(PISTA, "100.00", Optional.of(titular))), CRIADO_EM));
		var aprovado = incluido.pagarComCartao(CRIADO_EM.plusSeconds(60)).aprovarPagamento(CRIADO_EM.plusSeconds(120));

		repositorio.alterar(aprovado);

		var buscado = repositorio.buscarPorIdentificador(incluido.getIdentificador().orElseThrow());
		assertEquals(SituacaoPedido.APROVADO, buscado.getSituacao());
		assertEquals(Optional.of(FormaPagamento.CARTAO), buscado.getFormaPagamento());
		assertTrue(buscado.getIngressos().get(0).getCodigoValidacao().isPresent());
	}

	@Test
	void guardaCupomEDesconto() {
		var incluido = repositorio.incluir(reservar(PISTA, 2));
		var comCupom = new Pedido(incluido.getIdentificador(), incluido.getComprador(), incluido.getEvento(),
				incluido.getIngressos(), Optional.of(new CupomCodigo("AMIGO10")), new Dinheiro(new BigDecimal("20.00")),
				incluido.getCriadoEm(), incluido.getSituacao(), Optional.empty(), false);

		repositorio.alterar(comCupom);

		var buscado = repositorio.buscarPorIdentificador(incluido.getIdentificador().orElseThrow());
		assertEquals(Optional.of(new CupomCodigo("AMIGO10")), buscado.getCupom());
		assertEquals(new Dinheiro(new BigDecimal("180.00")), buscado.getTotal());
	}

	@Test
	void excluiPedido() {
		var identificador = repositorio.incluir(reservar(PISTA, 1)).getIdentificador().orElseThrow();

		repositorio.excluir(identificador);

		assertFalse(repositorio.existePorIdentificador(identificador));
	}

	@Test
	void existePorIdentificador() {
		var identificador = repositorio.incluir(reservar(PISTA, 1)).getIdentificador().orElseThrow();

		assertTrue(repositorio.existePorIdentificador(identificador));
		assertFalse(repositorio.existePorIdentificador(new PedidoIdentificador("999999")));
	}

	@Test
	void identificadorQueNaoENumericoNaoIdentificaNenhumPedido() {
		var identificador = new PedidoIdentificador("abc");

		assertFalse(repositorio.existePorIdentificador(identificador));
		assertThrows(AgregadoInexistenteExcecao.class, () -> repositorio.buscarPorIdentificador(identificador));
	}

	@Test
	void buscaDePedidoInexistenteLancaExcecao() {
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> repositorio.buscarPorIdentificador(new PedidoIdentificador("999999")));
	}

	@Test
	void contaUnidadesComprometidasDoLote() {
		repositorio.incluir(reservar(PISTA, 3));
		repositorio.incluir(reservar(VIP, 2));

		assertEquals(3, repositorio.contarUnidadesComprometidas(PISTA));
		assertEquals(2, repositorio.contarUnidadesComprometidas(VIP));
		assertEquals(0, repositorio.contarUnidadesComprometidas(new LoteIdentificador("L3")));
	}

	@Test
	void pedidoExpiradoNaoComprometeUnidades() {
		var incluido = repositorio.incluir(reservar(PISTA, 2));
		repositorio.incluir(reservar(PISTA, 1));

		repositorio.alterar(incluido.expirar(CRIADO_EM.plusSeconds(15 * 60)));

		assertEquals(1, repositorio.contarUnidadesComprometidas(PISTA));
	}

	@Test
	void pedidoPagoContinuaComprometendoUnidades() {
		var titular = new Titular("Lucas Silva", new Email("lucas@exemplo.com"));
		var incluido = repositorio.incluir(Pedido.reservar("ana", new EventoIdentificador("E1"),
				List.of(ingresso(PISTA, "100.00", Optional.of(titular))), CRIADO_EM));

		repositorio.alterar(incluido.pagarComCartao(CRIADO_EM.plusSeconds(60)).aprovarPagamento(CRIADO_EM.plusSeconds(90)));

		assertEquals(1, repositorio.contarUnidadesComprometidas(PISTA));
	}

	@Test
	void listaReservasVencidasAindaNaoPagas() {
		var vencida = repositorio.incluir(reservar(PISTA, 1));
		var vigente = repositorio.incluir(new Pedido(Optional.empty(), "bia", new EventoIdentificador("E1"),
				List.of(ingresso(PISTA, "100.00", Optional.empty())), Optional.empty(), Dinheiro.ZERO,
				CRIADO_EM.plusSeconds(10 * 60), SituacaoPedido.AGUARDANDO_PAGAMENTO, Optional.empty(), false));
		var expirado = repositorio.incluir(reservar(PISTA, 1));
		repositorio.alterar(expirado.expirar(CRIADO_EM.plus(Pedido.RESERVA_PRAZO)));

		var vencidas = repositorio.listarReservasVencidas(CRIADO_EM.plus(Pedido.RESERVA_PRAZO));

		assertEquals(List.of(vencida.getIdentificador().orElseThrow()), vencidas);
		assertFalse(vencidas.contains(vigente.getIdentificador().orElseThrow()));
	}

	@Test
	void reservaNaoVenceUmInstanteAntesDoPrazo() {
		repositorio.incluir(reservar(PISTA, 1));

		assertTrue(repositorio.listarReservasVencidas(CRIADO_EM.plus(Pedido.RESERVA_PRAZO).minusMillis(1)).isEmpty());
	}

	@Test
	void pedidoAprovadoNaoApareceComoVencido() {
		var titular = new Titular("Lucas Silva", new Email("lucas@exemplo.com"));
		var incluido = repositorio.incluir(Pedido.reservar("ana", new EventoIdentificador("E1"),
				List.of(ingresso(PISTA, "100.00", Optional.of(titular))), CRIADO_EM));
		repositorio.alterar(incluido.pagarComCartao(CRIADO_EM.plusSeconds(60)).aprovarPagamento(CRIADO_EM.plusSeconds(90)));

		assertTrue(repositorio.listarReservasVencidas(CRIADO_EM.plusSeconds(3600)).isEmpty());
	}

	private Pedido aprovado(int quantidade) {
		var titular = new Titular("Lucas Silva", new Email("lucas@exemplo.com"));
		var ingressos = java.util.stream.IntStream.range(0, quantidade)
				.mapToObj(i -> ingresso(PISTA, "100.00", Optional.of(titular))).toList();
		var incluido = repositorio.incluir(Pedido.reservar("ana", new EventoIdentificador("E1"), ingressos, CRIADO_EM));
		repositorio.alterar(incluido.pagarComCartao(CRIADO_EM.plusSeconds(60)).aprovarPagamento(CRIADO_EM.plusSeconds(90)));
		return repositorio.buscarPorIdentificador(incluido.getIdentificador().orElseThrow());
	}

	private static final PeriodoEvento PERIODO = new PeriodoEvento(Instant.parse("2027-03-15T20:00:00Z"),
			Instant.parse("2027-03-15T23:00:00Z"), java.time.ZoneOffset.UTC);

	@Test
	void preservaSituacaoCheckinsECodigosSubstituidosDosIngressos() {
		var pedido = aprovado(2);
		var codigoOriginal = pedido.getIngressos().get(0).getCodigoValidacao().orElseThrow();
		var agora = Instant.parse("2027-03-15T18:30:00Z");
		var transferido = pedido.transferirIngresso(1, new Titular("Bruna Lima", new Email("bruna@exemplo.com")), PERIODO,
				CRIADO_EM.plusSeconds(120));
		var codigoNovo = transferido.getIngressos().get(0).getCodigoValidacao().orElseThrow();
		var lido = transferido.registrarCheckin(codigoNovo, "porteiro", PERIODO, agora);
		repositorio.alterar(lido.reverterCheckin(codigoNovo, "porteiro", agora.plusSeconds(60)).registrarCheckin(codigoNovo,
				"porteiro", PERIODO, agora.plusSeconds(120)).cancelarIngresso(2, PERIODO, CRIADO_EM.plusSeconds(130)));

		var buscado = repositorio.buscarPorIdentificador(pedido.getIdentificador().orElseThrow());

		var primeiro = buscado.getIngressos().get(0);
		assertEquals(SituacaoIngresso.UTILIZADO, primeiro.getSituacao());
		assertEquals(List.of(codigoOriginal), primeiro.getCodigosSubstituidos());
		assertEquals(2, primeiro.getCheckins().size());
		assertTrue(primeiro.getCheckins().get(0).isRevertido());
		assertEquals(Optional.of("porteiro"), primeiro.getCheckins().get(0).getRevertidoPor());
		assertFalse(primeiro.getCheckins().get(1).isRevertido());
		assertEquals(SituacaoIngresso.CANCELADO, buscado.getIngressos().get(1).getSituacao());
	}

	@Test
	void ingressoCanceladoDevolveAUnidadeAoLote() {
		var pedido = aprovado(2);
		assertEquals(2, repositorio.contarUnidadesComprometidas(PISTA));

		repositorio.alterar(pedido.cancelarIngresso(1, PERIODO, CRIADO_EM.plusSeconds(120)));

		assertEquals(1, repositorio.contarUnidadesComprometidas(PISTA));
	}

	@Test
	void buscaOPedidoPeloCodigoAtualOuPeloCodigoSubstituido() {
		var pedido = aprovado(1);
		var codigoOriginal = pedido.getIngressos().get(0).getCodigoValidacao().orElseThrow();
		var transferido = pedido.transferirIngresso(1, new Titular("Bruna Lima", new Email("bruna@exemplo.com")), PERIODO,
				CRIADO_EM.plusSeconds(120));
		repositorio.alterar(transferido);
		var codigoNovo = transferido.getIngressos().get(0).getCodigoValidacao().orElseThrow();

		var identificador = pedido.getIdentificador();
		assertEquals(identificador, repositorio.buscarPorCodigoValidacao(codigoNovo).flatMap(Pedido::getIdentificador));
		assertEquals(identificador,
				repositorio.buscarPorCodigoValidacao(codigoOriginal).flatMap(Pedido::getIdentificador));
		assertTrue(repositorio.buscarPorCodigoValidacao(new CodigoValidacao("INEXISTENTE")).isEmpty());
	}

	@Test
	void codigoValidacaoEhPreservado() {
		var codigo = CodigoValidacao.gerar();
		var ingresso = new PedidoIngresso(PISTA, Optional.empty(), new Dinheiro(new BigDecimal("100.00")),
				Optional.of(new Titular("Lucas Silva", new Email("lucas@exemplo.com"))), Optional.of(codigo));
		var incluido = repositorio.incluir(new Pedido(Optional.empty(), "ana", new EventoIdentificador("E1"),
				List.of(ingresso), Optional.empty(), Dinheiro.ZERO, CRIADO_EM, SituacaoPedido.APROVADO,
				Optional.of(FormaPagamento.PIX), true));

		var buscado = repositorio.buscarPorIdentificador(incluido.getIdentificador().orElseThrow());

		assertEquals(Optional.of(codigo), buscado.getIngressos().get(0).getCodigoValidacao());
		assertTrue(buscado.isCobrancaPixGerada());
	}
}
