package school.cesar.bilhetepass.dominio.vendas.filaespera;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;
import school.cesar.bilhetepass.dominio.Autorizacao;
import school.cesar.bilhetepass.dominio.vendas.Mundo;
import school.cesar.bilhetepass.dominio.vendas.pedido.LoteIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.Pedido;
import school.cesar.bilhetepass.dominio.vendas.pedido.PedidoIdentificador;

public final class FilaEsperaStepDefinitions {
	private Mundo mundo() {
		return Mundo.atual();
	}

	private FilaEspera entrada(String comprador) {
		return mundo().filas.get(mundo().entradasPorComprador.get(comprador));
	}

	private FilaEspera minhaEntrada() {
		return entrada(mundo().usuario);
	}

	private void entrar(String lote) {
		var entrada = mundo().filaServico.entrar(new LoteIdentificador(lote));
		mundo().entradasPorComprador.put(entrada.getComprador(), entrada.getIdentificador().orElseThrow());
	}

	private void liberarUnidade(String lote) {
		mundo().unidadesExternas.merge(lote, -1, Integer::sum);
	}

	private void ofertarVaga(String lote) {
		mundo().comoSistema(() -> {
			mundo().filaServico.ofertarVaga(new LoteIdentificador(lote));
			return null;
		});
	}

	private void expirarOferta(String comprador) {
		mundo().comoSistema(() -> mundo().filaServico.expirarOferta(mundo().entradasPorComprador.get(comprador)));
	}

	private void rejeitada(Class<? extends RuntimeException> tipo, String mensagem) {
		assertNotNull(mundo().excecao, "Nenhuma exceção foi lançada");
		assertInstanceOf(tipo, mundo().excecao);
		assertEquals(mensagem, mundo().excecao.getMessage());
	}

	// Entrada na fila

	@Quando("eu entro na fila de espera do lote {string}")
	public void euEntroNaFila(String lote) {
		mundo().tentar(() -> entrar(lote));
		assertNull(mundo().excecao, () -> String.valueOf(mundo().excecao));
	}

	@Quando("eu tento entrar na fila de espera do lote {string}")
	public void euTentoEntrarNaFila(String lote) {
		mundo().tentar(() -> entrar(lote));
	}

	@Dado("que estou na fila de espera do lote {string}")
	public void estouNaFila(String lote) {
		entrar(lote);
	}

	@Dado("que o comprador {string} está na fila de espera do lote {string}")
	public void compradorNaFila(String comprador, String lote) {
		mundo().como(comprador, () -> {
			entrar(lote);
			return null;
		});
	}

	@Dado("que o comprador {string} está na fila de espera do lote {string} depois de mim")
	public void compradorNaFilaDepoisDeMim(String comprador, String lote) {
		compradorNaFila(comprador, lote);
	}

	@Dado("que ninguém está na fila de espera do lote {string}")
	public void ninguemNaFila(String lote) {
		assertTrue(mundo().filas.isEmpty());
	}

	@Entao("eu passo a ocupar a posição {int} da fila")
	public void ocupoPosicao(int posicao) {
		assertEquals(posicao, mundo().filaServico.posicao(minhaEntrada().getIdentificador().orElseThrow()));
	}

	@Entao("nenhuma unidade é reservada para mim")
	public void nenhumaUnidadeReservada() {
		assertTrue(mundo().pedidos.values().stream().noneMatch(p -> p.getComprador().equals(mundo().usuario)));
		assertEquals(SituacaoFilaEspera.AGUARDANDO, minhaEntrada().getSituacao());
	}

	@Entao("a entrada na fila é rejeitada porque o lote {string} possui unidades livres")
	public void entradaRejeitadaComLivres(String lote) {
		rejeitada(IllegalStateException.class, String.format(FilaEsperaServico.LOTE_COM_UNIDADES_LIVRES_MODELO, lote));
	}

	@Entao("a entrada na fila é rejeitada porque o lote {string} não está vigente")
	public void entradaRejeitadaForaDeVigencia(String lote) {
		rejeitada(IllegalStateException.class, String.format(FilaEsperaServico.LOTE_FORA_VIGENCIA_MODELO, lote));
	}

	@Entao("a entrada na fila é rejeitada porque o comprador já está na fila do lote {string}")
	public void entradaRejeitadaJaNaFila(String lote) {
		rejeitada(IllegalStateException.class, String.format(FilaEsperaServico.JA_NA_FILA_MODELO, lote));
	}

	// Ofertas

	@Quando("{int} unidade do lote {string} volta ao saldo livre")
	public void unidadeVoltaAoSaldoLivre(int unidades, String lote) {
		liberarUnidade(lote);
		ofertarVaga(lote);
	}

	@Dado("que recebi uma oferta de {int} unidade do lote {string}")
	public void recebiOferta(int unidades, String lote) {
		liberarUnidade(lote);
		ofertarVaga(lote);
		assertEquals(SituacaoFilaEspera.OFERTADA, minhaEntrada().getSituacao());
	}

	@Entao("eu recebo uma oferta de {int} unidade do lote {string} válida até as {int}:{int}")
	public void recebiOfertaValidaAte(int unidades, String lote, int hora, int minuto) {
		assertEquals(SituacaoFilaEspera.OFERTADA, minhaEntrada().getSituacao());
		assertEquals(Optional.of(mundo().horario(hora, minuto)), minhaEntrada().getOfertaVenceEm());
	}

	@Entao("o comprador {string} não recebe oferta")
	public void compradorNaoRecebeOferta(String comprador) {
		assertEquals(SituacaoFilaEspera.AGUARDANDO, entrada(comprador).getSituacao());
	}

	@Entao("o comprador {string} recebe uma oferta de {int} unidade do lote {string} válida até as {int}:{int}")
	public void compradorRecebeOfertaValidaAte(String comprador, int unidades, String lote, int hora, int minuto) {
		assertEquals(SituacaoFilaEspera.OFERTADA, entrada(comprador).getSituacao());
		assertEquals(Optional.of(mundo().horario(hora, minuto)), entrada(comprador).getOfertaVenceEm());
	}

	@Entao("o comprador {string} recebe uma oferta de {int} unidade do lote {string}")
	public void compradorRecebeOferta(String comprador, int unidades, String lote) {
		assertEquals(SituacaoFilaEspera.OFERTADA, entrada(comprador).getSituacao());
	}

	@Entao("{int} unidade do lote {string} está separada para a oferta")
	public void unidadeSeparada(int unidades, String lote) {
		assertEquals(unidades, mundo().ofertadas(lote));
	}

	// Aceitação, recusa e expiração

	private void aceitar() {
		Pedido pedido = mundo().filaServico.aceitarOferta(minhaEntrada().getIdentificador().orElseThrow());
		mundo().pedidoAtual = pedido.getIdentificador().orElseThrow();
		mundo().resultadoPedido = pedido;
	}

	@Quando("eu aceito a oferta")
	public void euAceitoAOferta() {
		mundo().tentar(this::aceitar);
		assertNull(mundo().excecao, () -> String.valueOf(mundo().excecao));
	}

	@Quando("eu tento aceitar a oferta")
	public void euTentoAceitarAOferta() {
		mundo().tentar(this::aceitar);
	}

	@Quando("eu recuso a oferta")
	public void euRecusoAOferta() {
		mundo().filaServico.recusarOferta(minhaEntrada().getIdentificador().orElseThrow());
	}

	@Entao("é criada uma reserva de {int} ingresso do lote {string} para mim")
	public void criadaReserva(int ingressos, String lote) {
		var pedido = mundo().pedidos.get(new PedidoIdentificador(mundo().pedidoAtual.toString()));
		assertNotNull(pedido);
		assertEquals(mundo().usuario, pedido.getComprador());
		assertEquals(ingressos, pedido.getUnidadesComprometidas(new LoteIdentificador(lote)));
	}

	@Entao("a aceitação é rejeitada porque a oferta está vencida")
	public void aceitacaoRejeitada() {
		rejeitada(IllegalStateException.class, FilaEspera.OFERTA_VENCIDA);
	}

	@Quando("a oferta é expirada")
	public void ofertaExpirada() {
		mundo().tentar(() -> expirarOferta(mundo().usuario));
		assertNull(mundo().excecao, () -> String.valueOf(mundo().excecao));
	}

	@Quando("a oferta é expirada novamente")
	public void ofertaExpiradaNovamente() {
		ofertaExpirada();
	}

	@Dado("que a oferta foi expirada")
	public void ofertaFoiExpirada() {
		expirarOferta(mundo().usuario);
	}

	@Quando("tento expirar a oferta às {int}:{int}")
	public void tentoExpirarOferta(int hora, int minuto) {
		mundo().relogio.definir(mundo().horario(hora, minuto));
		mundo().tentar(() -> expirarOferta(mundo().usuario));
	}

	@Entao("a expiração é rejeitada porque a oferta ainda está vigente")
	public void expiracaoRejeitada() {
		rejeitada(IllegalStateException.class, FilaEspera.OFERTA_VIGENTE);
	}

	@Entao("eu deixo a fila de espera")
	public void deixoAFila() {
		assertFalse(minhaEntrada().isAtiva());
		assertFalse(mundo().papeis.contains(Autorizacao.ADMINISTRADOR.name()));
	}

	@Quando("eu saio da fila de espera")
	public void euSaioDaFila() {
		mundo().tentar(this::sair);
		assertNull(mundo().excecao, () -> String.valueOf(mundo().excecao));
	}

	@Dado("que saí da fila de espera")
	public void saiDaFila() {
		sair();
	}

	@Quando("eu tento sair da fila de espera")
	public void euTentoSairDaFila() {
		mundo().tentar(this::sair);
	}

	@Entao("o comprador {string} passa a ocupar a posição {int} da fila")
	public void compradorOcupaPosicao(String comprador, int posicao) {
		var identificador = entrada(comprador).getIdentificador().orElseThrow();
		var atual = mundo().como(comprador, () -> mundo().filaServico.posicao(identificador));
		assertEquals(posicao, atual);
	}

	@Entao("a saída é rejeitada porque a entrada não está ativa")
	public void saidaRejeitada() {
		rejeitada(IllegalStateException.class, FilaEspera.NAO_ATIVA);
	}

	private void sair() {
		mundo().filaServico.sairDaFila(minhaEntrada().getIdentificador().orElseThrow());
	}
}
