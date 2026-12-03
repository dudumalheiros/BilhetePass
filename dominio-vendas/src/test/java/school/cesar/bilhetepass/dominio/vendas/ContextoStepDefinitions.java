package school.cesar.bilhetepass.dominio.vendas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.math.BigDecimal;

import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.Before;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;
import school.cesar.bilhetepass.dominio.vendas.pedido.EventoIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoEvento;

/**
 * Passos comuns às funcionalidades de vendas: evento, lotes, relógio e
 * comprador.
 */
public final class ContextoStepDefinitions {
	private Mundo mundo = Mundo.atual();

	@Before
	public void reiniciar() {
		mundo = Mundo.reiniciar();
	}

	@Dado("que existe o evento publicado {string}")
	public void existeEventoPublicado(String nome) {
		mundo.evento = new EventoIdentificador(nome);
		mundo.situacaoEvento = SituacaoEvento.PUBLICADO;
	}

	@Dado("que o evento está em rascunho")
	public void eventoEmRascunho() {
		mundo.situacaoEvento = SituacaoEvento.RASCUNHO;
	}

	@Dado("que o evento está cancelado")
	public void eventoCancelado() {
		mundo.situacaoEvento = SituacaoEvento.CANCELADO;
	}

	@Dado("que o evento possui o lote vigente {string} com {int} unidades ao preço de {double}")
	public void eventoPossuiLoteVigente(String nome, int quantidade, double preco) {
		mundo.adicionarLote(nome, quantidade, BigDecimal.valueOf(preco));
	}

	@Dado("que sou o comprador {string}")
	public void souComprador(String nome) {
		mundo.usuario = nome;
	}

	@Dado("que são {int}:{int}")
	public void dadoQueSao(int hora, int minuto) {
		mundo.relogio.definir(mundo.horario(hora, minuto));
	}

	@Quando("são {int}:{int}")
	public void quandoSao(int hora, int minuto) {
		mundo.relogio.definir(mundo.horario(hora, minuto));
	}

	@Dado("que o lote {string} está esgotado")
	public void loteEsgotado(String lote) {
		mundo.unidadesExternas.put(lote, mundo.lotes.get(lote).getQuantidade());
	}

	@Dado("que o lote {string} possui {int} unidades vendidas ou reservadas")
	public void loteComUnidadesComprometidas(String lote, int unidades) {
		mundo.unidadesExternas.put(lote, unidades);
	}

	@Dado("que o lote {string} possui {int} unidade livre")
	public void loteComUmaUnidadeLivre(String lote, int livres) {
		mundo.unidadesExternas.put(lote, mundo.lotes.get(lote).getQuantidade() - livres);
	}

	@Dado("que o lote {string} não está vigente")
	public void loteForaDeVigencia(String lote) {
		var atual = mundo.lotes.get(lote);
		mundo.lotes.put(lote,
				new school.cesar.bilhetepass.dominio.vendas.pedido.LoteVenda(atual.getIdentificador(),
						atual.getEvento(), atual.getQuantidade(), atual.getPreco(), Mundo.DIA.plusSeconds(30 * 86400),
						Mundo.DIA.plusSeconds(60 * 86400)));
	}

	@Quando("o preço do lote {string} passa a ser {double}")
	public void precoDoLoteMuda(String lote, double preco) {
		var atual = mundo.lotes.get(lote);
		mundo.lotes.put(lote,
				new school.cesar.bilhetepass.dominio.vendas.pedido.LoteVenda(atual.getIdentificador(),
						atual.getEvento(), atual.getQuantidade(),
						new school.cesar.bilhetepass.dominio.vendas.pedido.Dinheiro(BigDecimal.valueOf(preco)),
						atual.getInicio(), atual.getFim()));
	}

	@Entao("o lote {string} passa a ter {int} unidades livres")
	public void lotePassaATerLivres(String lote, int livres) {
		assertEquals(livres, mundo.livres(lote));
	}

	@Entao("o lote {string} continua com {int} unidades livres")
	public void loteContinuaComLivres(String lote, int livres) {
		assertEquals(livres, mundo.livres(lote));
	}

	@Entao("o lote {string} continua com {int} unidade livre")
	public void loteContinuaComUmaLivre(String lote, int livres) {
		assertEquals(livres, mundo.livres(lote));
	}

	@Entao("o lote {string} possui {int} unidades livres")
	public void lotePossuiLivres(String lote, int livres) {
		assertEquals(livres, mundo.livres(lote));
	}

	@Entao("o lote {string} possui {int} unidade livre")
	public void lotePossuiUmaLivre(String lote, int livres) {
		assertEquals(livres, mundo.livres(lote));
	}

	@Entao("a ação é rejeitada por falta de autorização")
	public void acaoRejeitadaPorFaltaDeAutorizacao() {
		assertInstanceOf(NaoAutorizadoExcecao.class, mundo.excecao);
	}
}
