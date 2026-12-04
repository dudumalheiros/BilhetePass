package school.cesar.bilhetepass.dominio.vendas.pedido;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.E;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;
import school.cesar.bilhetepass.dominio.vendas.Mundo;
import school.cesar.bilhetepass.dominio.vendas.pedido.Dinheiro;
import school.cesar.bilhetepass.dominio.vendas.pedido.PeriodoEvento;

public class IngressoStepDefinitions {
	private static final String PORTEIRO = "porteiro";

	private Mundo mundo() {
		return Mundo.atual();
	}

	private PedidoIdentificador pedidoId() {
		return mundo().pedidoAtual;
	}

	private PedidoIngresso ingresso(int numero) {
		return mundo().pedido().getIngressos().get(numero - 1);
	}

	private void substituir(int numero, java.util.function.UnaryOperator<PedidoIngresso> acao) {
		var pedido = mundo().pedido();
		var ingressos = new java.util.ArrayList<>(pedido.getIngressos());
		ingressos.set(numero - 1, acao.apply(ingressos.get(numero - 1)));
		mundo().pedidos.put(pedidoId(), new Pedido(pedido.getIdentificador(), pedido.getComprador(),
				pedido.getEvento(), ingressos, pedido.getCupom(), pedido.getDesconto(), pedido.getCriadoEm(),
				pedido.getSituacao(), pedido.getFormaPagamento(), pedido.isCobrancaPixGerada()));
	}

	private CodigoValidacao codigo(int numero) {
		return ingresso(numero).getCodigoValidacao().orElseThrow();
	}

	// ---- Preparação

	@Dado("que o evento começa às {int}:{int} e termina às {int}:{int}")
	public void eventoComeca(int horaInicio, int minutoInicio, int horaTermino, int minutoTermino) {
		mundo().periodo = new PeriodoEvento(mundo().horario(horaInicio, minutoInicio),
				mundo().horario(horaTermino, minutoTermino), java.time.ZoneOffset.UTC);
	}

	@Dado("que comprei {int} ingressos do lote {string} e o pedido foi aprovado")
	public void compreiIngressos(int quantidade, String lote) {
		var mundo = mundo();
		mundo.comprador = mundo.usuario;
		var pedido = mundo.pedidoServico
				.reservar(List.of(new SelecaoIngresso(new LoteIdentificador(lote), quantidade, Optional.empty())));
		mundo.pedidoAtual = pedido.getIdentificador().orElseThrow();
		var titulares = List.of(new Titular("Lucas Silva", new Email("lucas@exemplo.com")),
				new Titular("Ana Souza", new Email("ana@exemplo.com")));
		for (var i = 0; i < quantidade; i++) {
			mundo.pedidoServico.informarTitular(mundo.pedidoAtual, i + 1, titulares.get(i % titulares.size()));
		}
		mundo.pedidoServico.pagarComCartao(mundo.pedidoAtual);
		mundo.comoSistema(() -> mundo.pedidoServico.aprovarPagamento(mundo.pedidoAtual));
		mundo.codigosOriginais.clear();
		mundo.pedido().getIngressos().forEach(i -> mundo.codigosOriginais.add(i.getCodigoValidacao().orElseThrow()));
	}

	@Dado("que sou o usuário {string} com o e-mail {string}")
	public void souUsuarioComEmail(String usuario, String email) {
		mundo().usuario = usuario;
		mundo().emails.put(usuario, email);
	}

	@Dado("que sou integrante da equipe de entrada do evento")
	public void souDaEquipe() {
		mundo().usuario = PORTEIRO;
		mundo().equipe.add(PORTEIRO);
	}

	@Dado("que o lote {string} tem {int} unidades livres depois da compra")
	public void loteTemLivres(String lote, int livres) {
		assertEquals(livres, mundo().livres(lote));
	}

	@Dado("que o ingresso {int} foi cancelado")
	@Dado("que eu cancelei o ingresso {int}")
	public void ingressoFoiCancelado(int numero) {
		mundo().como(mundo().comprador, () -> mundo().pedidoServico.cancelarIngresso(pedidoId(), numero));
	}

	@Dado("que o ingresso {int} foi utilizado na portaria às {int}:{int}")
	public void ingressoFoiUtilizado(int numero, int hora, int minuto) {
		substituir(numero, i -> i.utilizar(mundo().horario(hora, minuto), PORTEIRO));
	}

	@Dado("que o ingresso {int} foi invalidado")
	public void ingressoFoiInvalidado(int numero) {
		substituir(numero, PedidoIngresso::invalidar);
	}

	@Dado("que o pedido ainda está aguardando pagamento")
	public void pedidoAguardandoPagamento() {
		var pedido = mundo().pedido();
		mundo().pedidos.put(pedidoId(),
				new Pedido(pedido.getIdentificador(), pedido.getComprador(), pedido.getEvento(), pedido.getIngressos(),
						pedido.getCupom(), pedido.getDesconto(), pedido.getCriadoEm(),
						SituacaoPedido.AGUARDANDO_PAGAMENTO, Optional.empty(), false));
	}

	@Dado("que o ingresso {int} é da categoria {string}")
	public void ingressoDeCategoria(int numero, String categoria) {
		substituir(numero, i -> new PedidoIngresso(i.getLote(), Optional.of(categoria), i.getPreco(), i.getTitular(),
				i.getCodigoValidacao()));
	}

	@Dado("que o código do ingresso {int} foi substituído por uma transferência")
	public void codigoSubstituido(int numero) {
		mundo().codigoAnterior = codigo(numero);
		mundo().como(mundo().comprador, () -> mundo().pedidoServico.transferirIngresso(pedidoId(), numero,
				new Titular("Bruna Lima", new Email("bruna@exemplo.com"))));
	}

	@Dado("que o ingresso {int} foi lido na portaria")
	public void ingressoFoiLido(int numero) {
		mundo().como(PORTEIRO, () -> mundo().pedidoServico.registrarCheckin(codigo(numero)));
	}

	@Dado("que o check-in do ingresso {int} foi revertido")
	public void checkinFoiRevertido(int numero) {
		mundo().como(PORTEIRO, () -> mundo().pedidoServico.reverterCheckin(codigo(numero), true));
	}

	// ---- Consulta

	@Quando("eu consulto o ingresso {int}")
	public void consulto(int numero) {
		mundo().ingressoConsultado = mundo().pedidoServico.consultarIngresso(pedidoId(), numero);
	}

	@Quando("eu tento consultar o ingresso {int}")
	public void tentoConsultar(int numero) {
		mundo().tentar(() -> consulto(numero));
	}

	@Entao("vejo o código de validação do ingresso {int}")
	public void vejoCodigo(int numero) {
		assertNotNull(mundo().ingressoConsultado);
		assertEquals(ingresso(numero).getCodigoValidacao(), mundo().ingressoConsultado.getCodigoValidacao());
		assertTrue(mundo().ingressoConsultado.getCodigoValidacao().isPresent());
	}

	// ---- Correção, transferência e cancelamento

	@Quando("eu corrijo o titular do ingresso {int} para {string} com o e-mail {string}")
	public void corrijo(int numero, String nome, String email) {
		mundo().pedidoServico.corrigirTitular(pedidoId(), numero, new Titular(nome, new Email(email)));
	}

	@Quando("eu tento corrigir o titular do ingresso {int} para {string} com o e-mail {string}")
	public void tentoCorrigir(int numero, String nome, String email) {
		mundo().tentar(() -> corrijo(numero, nome, email));
	}

	@Quando("eu transfiro o ingresso {int} para {string} com o e-mail {string}")
	public void transfiro(int numero, String nome, String email) {
		mundo().pedidoServico.transferirIngresso(pedidoId(), numero, new Titular(nome, new Email(email)));
	}

	@Quando("eu tento transferir o ingresso {int} para {string} com o e-mail {string}")
	public void tentoTransferir(int numero, String nome, String email) {
		mundo().tentar(() -> transfiro(numero, nome, email));
	}

	@Quando("eu cancelo o ingresso {int}")
	public void cancelo(int numero) {
		mundo().pedidoServico.cancelarIngresso(pedidoId(), numero);
	}

	@Quando("eu tento cancelar o ingresso {int}")
	public void tentoCancelar(int numero) {
		mundo().tentar(() -> cancelo(numero));
	}

	@Entao("o titular do ingresso {int} é {string} com o e-mail {string}")
	public void titularE(int numero, String nome, String email) {
		assertEquals(Optional.of(new Titular(nome, new Email(email))), ingresso(numero).getTitular());
	}

	@E("o código de validação do ingresso {int} não mudou")
	public void codigoNaoMudou(int numero) {
		assertEquals(mundo().codigosOriginais.get(numero - 1), codigo(numero));
	}

	@E("o código de validação do ingresso {int} mudou")
	public void codigoMudou(int numero) {
		assertNotEquals(mundo().codigosOriginais.get(numero - 1), codigo(numero));
	}

	@E("o pedido continua com {int} ingressos emitidos")
	public void pedidoContinuaComIngressos(int quantidade) {
		assertEquals(quantidade, mundo().pedido().getIngressos().size());
		assertTrue(mundo().pedido().getIngressos().stream().allMatch(i -> i.getCodigoValidacao().isPresent()));
	}

	@Entao("o ingresso {int} fica cancelado")
	public void ingressoFicaCancelado(int numero) {
		assertEquals(SituacaoIngresso.CANCELADO, ingresso(numero).getSituacao());
	}

	@Entao("o ingresso {int} continua válido")
	@Entao("o ingresso {int} volta a ficar válido")
	public void ingressoValido(int numero) {
		assertEquals(SituacaoIngresso.VALIDO, ingresso(numero).getSituacao());
	}

	@Entao("o ingresso {int} fica utilizado")
	public void ingressoUtilizado(int numero) {
		assertEquals(SituacaoIngresso.UTILIZADO, ingresso(numero).getSituacao());
	}

	@E("o pedido continua aprovado")
	public void pedidoContinuaAprovado() {
		assertEquals(SituacaoPedido.APROVADO, mundo().pedido().getSituacao());
	}

	@E("o valor do pedido continua {double}")
	public void valorContinua(double valor) {
		assertEquals(new Dinheiro(BigDecimal.valueOf(valor)), mundo().pedido().getTotal());
	}

	@Entao("a operação é rejeitada informando que {}")
	public void operacaoRejeitada(String motivo) {
		assertNotNull(mundo().excecao, "A operação deveria ter sido rejeitada");
		assertTrue(mundo().excecao.getMessage().toLowerCase().contains(motivo.toLowerCase()),
				"Mensagem recebida: " + mundo().excecao.getMessage());
	}

	// ---- Portaria

	@Quando("eu leio o código do ingresso {int} na portaria")
	public void leioCodigo(int numero) {
		mundo().leitura = mundo().pedidoServico.registrarCheckin(codigo(numero));
	}

	@Quando("eu tento ler o código do ingresso {int} na portaria")
	public void tentoLerCodigo(int numero) {
		mundo().tentar(() -> leioCodigo(numero));
	}

	@Quando("eu leio o código anterior do ingresso {int} na portaria")
	public void leioCodigoAnterior(int numero) {
		mundo().tentar(() -> mundo().leitura = mundo().pedidoServico.registrarCheckin(mundo().codigoAnterior));
	}

	@Quando("eu tento ler o código {string} na portaria")
	public void tentoLerCodigoInformado(String codigo) {
		mundo().tentar(() -> mundo().pedidoServico.registrarCheckin(new CodigoValidacao(codigo)));
	}

	@Entao("a leitura é negada informando que {}")
	public void leituraNegada(String motivo) {
		operacaoRejeitada(motivo);
	}

	@Entao("o check-in do ingresso {int} é registrado às {int}:{int}")
	public void checkinRegistrado(int numero, int hora, int minuto) {
		var registro = ingresso(numero).getCheckinAtivo().orElseThrow();
		assertEquals(mundo().horario(hora, minuto), registro.getRegistradoEm());
		assertEquals(PORTEIRO, registro.getOperador());
		assertNotNull(mundo().leitura);
	}

	@Quando("eu reverto o check-in do ingresso {int} confirmando a reversão")
	public void revertoConfirmando(int numero) {
		mundo().tentar(() -> mundo().pedidoServico.reverterCheckin(codigo(numero), true));
	}

	@Quando("eu tento reverter o check-in do ingresso {int} confirmando a reversão")
	public void tentoReverterConfirmando(int numero) {
		revertoConfirmando(numero);
	}

	@Quando("eu tento reverter o check-in do ingresso {int} sem confirmar")
	public void tentoReverterSemConfirmar(int numero) {
		mundo().tentar(() -> mundo().pedidoServico.reverterCheckin(codigo(numero), false));
	}

	@Entao("o histórico do ingresso {int} preserva o check-in revertido das {int}:{int}")
	public void historicoPreserva(int numero, int hora, int minuto) {
		Instant esperado = mundo().horario(hora, minuto);
		var preservado = ingresso(numero).getCheckins().stream()
				.anyMatch(r -> r.isRevertido() && r.getRegistradoEm().equals(esperado));
		assertTrue(preservado, "O check-in revertido não está no histórico");
		assertNull(mundo().excecao);
	}

	@E("o histórico do ingresso {int} possui {int} registros de check-in")
	public void historicoPossui(int numero, int quantidade) {
		assertEquals(quantidade, ingresso(numero).getCheckins().size());
	}
}
