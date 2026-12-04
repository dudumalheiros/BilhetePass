package school.cesar.bilhetepass.infraestrutura.atendimento.chamado;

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
import school.cesar.bilhetepass.dominio.Dinheiro;
import school.cesar.bilhetepass.dominio.atendimento.chamado.Chamado;
import school.cesar.bilhetepass.dominio.atendimento.chamado.ChamadoIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.chamado.DecisaoReembolso;
import school.cesar.bilhetepass.dominio.atendimento.chamado.EventoIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.chamado.Mensagem;
import school.cesar.bilhetepass.dominio.atendimento.chamado.MensagemIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.chamado.PedidoIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.chamado.SituacaoChamado;
import school.cesar.bilhetepass.dominio.atendimento.chamado.TipoChamado;

@DataJpaTest
class ChamadoRepositorioTest {
	private static final ChamadoIdentificador C1 = new ChamadoIdentificador("C1");
	private static final PedidoIdentificador P1 = new PedidoIdentificador("P1");
	private static final Instant ABERTO_EM = Instant.parse("2027-01-10T12:00:00Z");

	@Autowired
	private IChamadoRepositorioJpa repositorioJpa;

	private ChamadoRepositorio repositorio;

	@BeforeEach
	void configurar() {
		repositorio = new ChamadoRepositorio(repositorioJpa);
	}

	private static Chamado criar(String identificador, TipoChamado tipo, String pedido, String comprador) {
		var mensagem = new Mensagem(new MensagemIdentificador(identificador + "-1"), comprador, "Primeira mensagem",
				ABERTO_EM);
		return new Chamado(new ChamadoIdentificador(identificador), new PedidoIdentificador(pedido),
				new EventoIdentificador("E1"), comprador, tipo, Optional.empty(), Optional.of(List.of(mensagem)),
				Optional.empty(), Optional.empty(), Optional.empty(), ABERTO_EM, Optional.empty());
	}

	@Test
	void incluiEBuscaPorIdentificador() {
		repositorio.incluir(criar("C1", TipoChamado.DUVIDA, "P1", "ana"));

		var chamado = repositorio.buscarPorIdentificador(C1);

		assertEquals(P1, chamado.getPedido());
		assertEquals(new EventoIdentificador("E1"), chamado.getEvento());
		assertEquals("ana", chamado.getComprador());
		assertEquals(TipoChamado.DUVIDA, chamado.getTipo());
		assertEquals(SituacaoChamado.ABERTO, chamado.getSituacao());
		assertEquals(ABERTO_EM, chamado.getAbertoEm());
	}

	@Test
	void buscaPorIdentificadorInexistenteLancaExcecao() {
		assertThrows(AgregadoInexistenteExcecao.class, () -> repositorio.buscarPorIdentificador(C1));
	}

	@Test
	void persisteAsMensagensNaOrdemDaLista() {
		repositorio.incluir(criar("C1", TipoChamado.DUVIDA, "P1", "ana"));
		var chamado = repositorio.buscarPorIdentificador(C1);

		repositorio.alterar(chamado.responder("atendente", "Segunda mensagem", ABERTO_EM));

		var mensagens = repositorio.buscarPorIdentificador(C1).getMensagens();
		assertEquals(2, mensagens.size());
		assertEquals("Primeira mensagem", mensagens.get(0).getTexto());
		assertEquals("Segunda mensagem", mensagens.get(1).getTexto());
		assertEquals("atendente", mensagens.get(1).getAutor());
	}

	@Test
	void persisteOEncerramentoComResolucao() {
		repositorio.incluir(criar("C1", TipoChamado.DUVIDA, "P1", "ana"));
		var chamado = repositorio.buscarPorIdentificador(C1);

		repositorio.alterar(chamado.encerrar("Dúvida esclarecida"));

		var encerrado = repositorio.buscarPorIdentificador(C1);
		assertEquals(SituacaoChamado.ENCERRADO, encerrado.getSituacao());
		assertEquals(Optional.of("Dúvida esclarecida"), encerrado.getResolucao());
	}

	@Test
	void persisteADecisaoEOValorEstornado() {
		repositorio.incluir(criar("C1", TipoChamado.REEMBOLSO, "P1", "ana"));
		var chamado = repositorio.buscarPorIdentificador(C1);

		repositorio.alterar(chamado.aprovarReembolso(new Dinheiro(new BigDecimal("160.00")), ABERTO_EM));

		var decidido = repositorio.buscarPorIdentificador(C1);
		assertEquals(Optional.of(DecisaoReembolso.APROVADO), decidido.getDecisao());
		assertEquals(Optional.of(new Dinheiro(new BigDecimal("160.00"))), decidido.getValorEstornado());
		assertEquals(Optional.of(ABERTO_EM), decidido.getDecididoEm());
		assertTrue(decidido.decidido());
	}

	@Test
	void recusaNaoGravaValorEstornado() {
		repositorio.incluir(criar("C1", TipoChamado.REEMBOLSO, "P1", "ana"));
		var chamado = repositorio.buscarPorIdentificador(C1);

		repositorio.alterar(chamado.recusarReembolso("Fora do prazo", ABERTO_EM));

		var decidido = repositorio.buscarPorIdentificador(C1);
		assertEquals(Optional.of(DecisaoReembolso.RECUSADO), decidido.getDecisao());
		assertTrue(decidido.getValorEstornado().isEmpty());
	}

	@Test
	void existeReembolsoEmAnaliseApenasEnquantoNaoDecidido() {
		repositorio.incluir(criar("C1", TipoChamado.REEMBOLSO, "P1", "ana"));

		assertTrue(repositorio.existeReembolsoEmAnalise(P1));

		var chamado = repositorio.buscarPorIdentificador(C1);
		repositorio.alterar(chamado.recusarReembolso("Fora do prazo", ABERTO_EM));

		assertFalse(repositorio.existeReembolsoEmAnalise(P1));
	}

	@Test
	void duvidaNaoContaComoReembolsoEmAnalise() {
		repositorio.incluir(criar("C1", TipoChamado.DUVIDA, "P1", "ana"));

		assertFalse(repositorio.existeReembolsoEmAnalise(P1));
	}

	@Test
	void existeAutorizacaoDeCategoriaEspecialApenasAposEncerramento() {
		repositorio.incluir(criar("C1", TipoChamado.CATEGORIA_ESPECIAL, "P1", "ana"));

		assertFalse(repositorio.existeAutorizacaoDeCategoriaEspecial("ana", "estudante"));

		var chamado = repositorio.buscarPorIdentificador(C1);
		repositorio.alterar(chamado.encerrar("Categoria de estudante autorizada"));

		assertTrue(repositorio.existeAutorizacaoDeCategoriaEspecial("ana", "estudante"));
		assertFalse(repositorio.existeAutorizacaoDeCategoriaEspecial("bruno", "estudante"));
		assertFalse(repositorio.existeAutorizacaoDeCategoriaEspecial("ana", "idoso"));
	}

	@Test
	void exclui() {
		repositorio.incluir(criar("C1", TipoChamado.DUVIDA, "P1", "ana"));

		repositorio.excluir(C1);

		assertFalse(repositorio.existePorIdentificador(C1));
	}
}
