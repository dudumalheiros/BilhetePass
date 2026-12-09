package school.cesar.bilhetepass.dominio.vendas.pedido;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;
import school.cesar.bilhetepass.dominio.vendas.Mundo;

public final class PedidoStepDefinitions {
	private static final String MEIA = PedidoIngresso.CATEGORIA_MEIA_ENTRADA;

	private Mundo mundo() {
		return Mundo.atual();
	}

	private static Dinheiro dinheiro(double valor) {
		return new Dinheiro(BigDecimal.valueOf(valor));
	}

	private static Instant instante(Mundo mundo, int hora, int minuto) {
		return mundo.horario(hora, minuto);
	}

	private void reservar(int quantidade, String lote, Optional<String> categoria) {
		var pedido = mundo().pedidoServico
				.reservar(List.of(new SelecaoIngresso(new LoteIdentificador(lote), quantidade, categoria)));
		mundo().pedidoAtual = pedido.getIdentificador().orElseThrow();
		mundo().resultadoPedido = pedido;
	}

	private void tentarReservar(int quantidade, String lote, Optional<String> categoria) {
		mundo().tentar(() -> reservar(quantidade, lote, categoria));
	}

	private void informarTitular(String nome, String email, int ingresso) {
		mundo().resultadoPedido = mundo().pedidoServico.informarTitular(mundo().pedidoAtual, ingresso,
				new Titular(nome, new Email(email)));
	}

	private void atualizar(Pedido pedido) {
		mundo().resultadoPedido = pedido;
	}

	private void rejeitada(Class<? extends RuntimeException> tipo, String mensagem) {
		assertNotNull(mundo().excecao, "Nenhuma exceção foi lançada");
		assertInstanceOf(tipo, mundo().excecao);
		assertEquals(mensagem, mundo().excecao.getMessage());
	}

	// Reserva

	@Quando("eu reservo {int} ingressos do lote {string}")
	public void reservoIngressos(int quantidade, String lote) {
		mundo().tentar(() -> reservar(quantidade, lote, Optional.empty()));
	}

	@Dado("que reservei {int} ingresso do lote {string}")
	public void reserveiUmIngresso(int quantidade, String lote) {
		reservar(quantidade, lote, Optional.empty());
	}

	@Dado("que reservei {int} ingressos do lote {string}")
	public void reserveiIngressos(int quantidade, String lote) {
		reservar(quantidade, lote, Optional.empty());
	}

	@Dado("que reservei {int} ingresso de meia-entrada do lote {string} e {int} ingresso de meia-entrada do lote {string}")
	public void reserveiMeiaEmDoisLotes(int quantidade1, String lote1, int quantidade2, String lote2) {
		var pedido = mundo().pedidoServico.reservar(List.of(
				new SelecaoIngresso(new LoteIdentificador(lote1), quantidade1, Optional.of(MEIA)),
				new SelecaoIngresso(new LoteIdentificador(lote2), quantidade2, Optional.of(MEIA))));
		mundo().pedidoAtual = pedido.getIdentificador().orElseThrow();
		atualizar(pedido);
	}

	@Dado("que reservei {int} ingresso de meia-entrada do lote {string} e {int} ingresso inteiro do lote {string}")
	public void reserveiMeiaEInteira(int quantidade1, String lote1, int quantidade2, String lote2) {
		var pedido = mundo().pedidoServico.reservar(List.of(
				new SelecaoIngresso(new LoteIdentificador(lote1), quantidade1, Optional.of(MEIA)),
				new SelecaoIngresso(new LoteIdentificador(lote2), quantidade2, Optional.empty())));
		mundo().pedidoAtual = pedido.getIdentificador().orElseThrow();
		atualizar(pedido);
	}

	@Dado("que reservei {int} ingresso de meia-entrada do lote {string}")
	public void reserveiMeia(int quantidade, String lote) {
		reservar(quantidade, lote, Optional.of(MEIA));
	}

	@Entao("a reserva é rejeitada porque a autorização para a categoria {string} vale para um único ingresso")
	public void rejeitadaMaisDeUmIngresso(String categoria) {
		rejeitada(IllegalStateException.class, String.format(PedidoServico.CATEGORIA_UM_INGRESSO_MODELO, categoria));
	}

	@Entao("a reserva é rejeitada porque a autorização para a categoria {string} já foi usada")
	public void rejeitadaAutorizacaoUsada(String categoria) {
		rejeitada(IllegalStateException.class, String.format(PedidoServico.CATEGORIA_JA_UTILIZADA_MODELO, categoria));
	}

	@Quando("eu reservo {int} ingresso de meia-entrada do lote {string}")
	public void reservoMeiaEntrada(int quantidade, String lote) {
		mundo().tentar(() -> reservar(quantidade, lote, Optional.of(MEIA)));
	}

	@Quando("eu tento reservar {int} ingresso do lote {string}")
	public void tentoReservarUm(int quantidade, String lote) {
		tentarReservar(quantidade, lote, Optional.empty());
	}

	@Quando("eu tento reservar {int} ingressos do lote {string}")
	public void tentoReservarVarios(int quantidade, String lote) {
		tentarReservar(quantidade, lote, Optional.empty());
	}

	@Quando("eu tento reservar {int} ingresso de meia-entrada do lote {string}")
	public void tentoReservarMeia(int quantidade, String lote) {
		tentarReservar(quantidade, lote, Optional.of(MEIA));
	}

	@Dado("que possuo autorização para a categoria {string}")
	public void possuoAutorizacao(String categoria) {
		mundo().categoriasAutorizadas.add(categoria);
	}

	@Entao("a reserva é criada com sucesso")
	public void reservaCriada() {
		assertNull(mundo().excecao, () -> String.valueOf(mundo().excecao));
		assertNotNull(mundo().pedido());
	}

	@Entao("o pedido fica aguardando pagamento")
	public void pedidoAguardandoPagamento() {
		assertEquals(SituacaoPedido.AGUARDANDO_PAGAMENTO, mundo().pedido().getSituacao());
	}

	@Entao("o pedido volta a aguardar pagamento")
	public void pedidoVoltaAAguardarPagamento() {
		assertEquals(SituacaoPedido.AGUARDANDO_PAGAMENTO, mundo().pedido().getSituacao());
	}

	@Entao("o pedido fica aguardando aprovação")
	public void pedidoAguardandoAprovacao() {
		assertNull(mundo().excecao, () -> String.valueOf(mundo().excecao));
		assertEquals(SituacaoPedido.AGUARDANDO_APROVACAO, mundo().pedido().getSituacao());
	}

	@Entao("o pedido fica aprovado")
	public void pedidoAprovado() {
		assertEquals(SituacaoPedido.APROVADO, mundo().pedido().getSituacao());
	}

	@Entao("o pedido fica expirado")
	public void pedidoExpirado() {
		assertNull(mundo().excecao, () -> String.valueOf(mundo().excecao));
		assertEquals(SituacaoPedido.EXPIRADO, mundo().pedido().getSituacao());
	}

	@Entao("a reserva é rejeitada porque o evento não está publicado")
	public void rejeitadaEventoNaoPublicado() {
		rejeitada(IllegalStateException.class,
				String.format(PedidoServico.EVENTO_NAO_PUBLICADO_MODELO, mundo().evento));
	}

	@Entao("a reserva é rejeitada porque o evento está cancelado")
	public void rejeitadaEventoCancelado() {
		rejeitada(IllegalStateException.class, String.format(PedidoServico.EVENTO_CANCELADO_MODELO, mundo().evento));
	}

	@Entao("a reserva é rejeitada porque o lote {string} possui apenas {int} unidades livres")
	public void rejeitadaSaldoInsuficiente(String lote, int livres) {
		rejeitada(IllegalStateException.class,
				String.format(PedidoServico.LOTE_SALDO_INSUFICIENTE_MODELO, lote, livres));
	}

	@Entao("a reserva é rejeitada porque o lote {string} está esgotado")
	public void rejeitadaLoteEsgotado(String lote) {
		rejeitada(IllegalStateException.class, String.format(PedidoServico.LOTE_ESGOTADO_MODELO, lote));
	}

	@Entao("a reserva é rejeitada porque o lote {string} não está vigente")
	public void rejeitadaLoteForaDeVigencia(String lote) {
		rejeitada(IllegalStateException.class, String.format(PedidoServico.LOTE_FORA_VIGENCIA_MODELO, lote));
	}

	@Entao("a reserva é rejeitada porque a quantidade deve ser maior que zero")
	public void rejeitadaQuantidade() {
		rejeitada(IllegalArgumentException.class, SelecaoIngresso.QUANTIDADE_INVALIDA);
	}

	@Entao("a reserva é rejeitada porque o comprador não possui autorização para a categoria {string}")
	public void rejeitadaCategoria(String categoria) {
		rejeitada(IllegalStateException.class, String.format(PedidoServico.CATEGORIA_NAO_AUTORIZADA_MODELO, categoria));
	}

	// Preço e prazo

	@Entao("o subtotal do pedido é {double}")
	public void subtotalDoPedido(double valor) {
		assertEquals(dinheiro(valor), mundo().pedido().getSubtotal());
	}

	@Entao("o subtotal do pedido continua sendo {double}")
	public void subtotalContinuaSendo(double valor) {
		assertEquals(dinheiro(valor), mundo().pedido().getSubtotal());
	}

	@Entao("a reserva vence às {int}:{int}")
	public void reservaVenceAs(int hora, int minuto) {
		assertEquals(instante(mundo(), hora, minuto), mundo().pedido().getVencimento());
	}

	@Entao("a reserva continua vigente")
	public void reservaVigente() {
		assertTrue(mundo().pedido().isVigente(mundo().relogio.instant()));
	}

	@Entao("a reserva está vencida")
	public void reservaVencida() {
		assertFalse(mundo().pedido().isVigente(mundo().relogio.instant()));
	}

	// Expiração

	@Dado("que a reserva foi expirada")
	public void reservaFoiExpirada() {
		atualizar(mundo().comoSistema(() -> mundo().pedidoServico.expirar(mundo().pedidoAtual)));
	}

	@Quando("a reserva é expirada")
	public void reservaExpirada() {
		mundo().tentar(() -> reservaFoiExpirada());
	}

	@Quando("a reserva é expirada novamente")
	public void reservaExpiradaNovamente() {
		mundo().tentar(() -> reservaFoiExpirada());
	}

	@Quando("tento expirar a reserva às {int}:{int}")
	public void tentoExpirarAs(int hora, int minuto) {
		mundo().relogio.definir(instante(mundo(), hora, minuto));
		mundo().tentar(() -> reservaFoiExpirada());
	}

	@Quando("tento expirar a reserva")
	public void tentoExpirar() {
		mundo().tentar(() -> reservaFoiExpirada());
	}

	@Entao("a expiração é rejeitada porque a reserva ainda está vigente")
	public void expiracaoRejeitadaVigente() {
		rejeitada(IllegalStateException.class, Pedido.RESERVA_VIGENTE);
	}

	@Entao("a expiração é rejeitada porque o pedido já foi pago")
	public void expiracaoRejeitadaPago() {
		rejeitada(IllegalStateException.class, Pedido.JA_PAGO);
	}

	// Titulares

	@Dado("que informei o titular {string} com e-mail {string} para o ingresso {int}")
	public void informeiTitular(String nome, String email, int ingresso) {
		informarTitular(nome, email, ingresso);
	}

	@Quando("informo o titular {string} com e-mail {string} para o ingresso {int}")
	public void informoTitular(String nome, String email, int ingresso) {
		informarTitular(nome, email, ingresso);
	}

	@Quando("tento informar o titular {string} com e-mail {string} para o ingresso {int}")
	public void tentoInformarTitular(String nome, String email, int ingresso) {
		mundo().tentar(() -> informarTitular(nome, email, ingresso));
	}

	@Entao("todos os ingressos do pedido têm titular")
	public void todosTemTitular() {
		assertTrue(mundo().pedido().getIngressos().stream().allMatch(i -> i.getTitular().isPresent()));
	}

	@Entao("o titular do ingresso {int} continua sendo {string}")
	public void titularContinuaSendo(int ingresso, String nome) {
		assertEquals(nome, mundo().pedido().getIngressos().get(ingresso - 1).getTitular().orElseThrow().getNome());
	}

	@Entao("a identificação é rejeitada porque o nome do titular está em branco")
	public void identificacaoNomeEmBranco() {
		rejeitada(IllegalArgumentException.class, "Nome do titular em branco");
	}

	@Entao("a identificação é rejeitada porque o e-mail do titular é inválido")
	public void identificacaoEmailInvalido() {
		assertInstanceOf(IllegalArgumentException.class, mundo().excecao);
		assertTrue(mundo().excecao.getMessage().startsWith("O e-mail do titular é inválido"));
	}

	@Entao("a identificação é rejeitada porque o pedido não possui o ingresso {int}")
	public void identificacaoIngressoInexistente(int ingresso) {
		rejeitada(IllegalArgumentException.class, String.format(Pedido.INGRESSO_INEXISTENTE_MODELO, ingresso));
	}

	// Cupom

	@Dado("que existe o cupom {string} de {int}% ativo e dentro da validade")
	public void cupomPercentual(String codigo, int percentual) {
		mundo().cupons.put(codigo, mundo().cupom(codigo, true, BigDecimal.valueOf(percentual), true,
				Mundo.DIA.plusSeconds(30 * 86400), 100));
	}

	@Dado("que existe o cupom {string} de {double} ativo e dentro da validade")
	public void cupomValorFixo(String codigo, double valor) {
		mundo().cupons.put(codigo,
				mundo().cupom(codigo, false, BigDecimal.valueOf(valor), true, Mundo.DIA.plusSeconds(30 * 86400), 100));
	}

	@Dado("que existe o cupom {string} de {int}% desativado")
	public void cupomDesativado(String codigo, int percentual) {
		mundo().cupons.put(codigo, mundo().cupom(codigo, true, BigDecimal.valueOf(percentual), false,
				Mundo.DIA.plusSeconds(30 * 86400), 100));
	}

	@Dado("que existe o cupom {string} de {int}% com validade encerrada")
	public void cupomVencido(String codigo, int percentual) {
		mundo().cupons.put(codigo, mundo().cupom(codigo, true, BigDecimal.valueOf(percentual), true,
				Mundo.DIA.minusSeconds(86400), 100));
	}

	@Dado("que existe o cupom {string} de {int}% sem usos disponíveis")
	public void cupomSemUsos(String codigo, int percentual) {
		mundo().cupons.put(codigo, mundo().cupom(codigo, true, BigDecimal.valueOf(percentual), true,
				Mundo.DIA.plusSeconds(30 * 86400), 0));
	}

	@Dado("que apliquei o cupom {string}")
	public void apliqueiCupom(String codigo) {
		atualizar(mundo().pedidoServico.aplicarCupom(mundo().pedidoAtual, new CupomCodigo(codigo)));
	}

	@Quando("aplico o cupom {string}")
	public void aplicoCupom(String codigo) {
		mundo().tentar(() -> apliqueiCupom(codigo));
		assertNull(mundo().excecao, () -> String.valueOf(mundo().excecao));
	}

	@Quando("tento aplicar o cupom {string}")
	public void tentoAplicarCupom(String codigo) {
		mundo().tentar(() -> apliqueiCupom(codigo));
	}

	@Entao("o desconto do pedido é {double}")
	public void descontoDoPedido(double valor) {
		assertEquals(dinheiro(valor), mundo().pedido().getDesconto());
	}

	@Entao("o total a pagar é {double}")
	public void totalAPagar(double valor) {
		assertEquals(dinheiro(valor), mundo().pedido().getTotal());
	}

	@Entao("a aplicação é rejeitada porque não existe o cupom {string}")
	public void aplicacaoCupomInexistente(String codigo) {
		assertInstanceOf(AgregadoInexistenteExcecao.class, mundo().excecao);
		assertEquals(String.format(PedidoServico.CUPOM_INEXISTENTE_MODELO, codigo), mundo().excecao.getMessage());
	}

	@Entao("a aplicação é rejeitada porque o cupom {string} não está ativo")
	public void aplicacaoCupomInativo(String codigo) {
		rejeitada(IllegalStateException.class, String.format(Pedido.CUPOM_INATIVO_MODELO, codigo));
	}

	@Entao("a aplicação é rejeitada porque o cupom {string} está fora da validade")
	public void aplicacaoCupomVencido(String codigo) {
		rejeitada(IllegalStateException.class, String.format(Pedido.CUPOM_FORA_VALIDADE_MODELO, codigo));
	}

	@Entao("a aplicação é rejeitada porque o cupom {string} não possui usos disponíveis")
	public void aplicacaoCupomSemUsos(String codigo) {
		rejeitada(IllegalStateException.class, String.format(Pedido.CUPOM_SEM_USOS_MODELO, codigo));
	}

	@Entao("a aplicação é rejeitada porque o pedido já possui um cupom")
	public void aplicacaoJaPossuiCupom() {
		rejeitada(IllegalStateException.class, Pedido.CUPOM_EXISTENTE);
	}

	// Pagamento

	private void pagarComCartao() {
		atualizar(mundo().pedidoServico.pagarComCartao(mundo().pedidoAtual));
	}

	private void aprovar() {
		atualizar(mundo().comoSistema(() -> mundo().pedidoServico.aprovarPagamento(mundo().pedidoAtual)));
	}

	private void recusar() {
		atualizar(mundo().comoSistema(() -> mundo().pedidoServico.recusarPagamento(mundo().pedidoAtual)));
	}

	@Dado("que paguei o pedido com cartão")
	public void paguei() {
		pagarComCartao();
	}

	@Quando("pago o pedido com cartão")
	public void pago() {
		mundo().tentar(this::pagarComCartao);
	}

	@Quando("pago o pedido com cartão novamente")
	public void pagoNovamente() {
		mundo().tentar(this::pagarComCartao);
	}

	@Quando("tento pagar o pedido com cartão")
	public void tentoPagar() {
		mundo().tentar(this::pagarComCartao);
	}

	@Quando("tento pagar o pedido com cartão novamente")
	public void tentoPagarNovamente() {
		mundo().tentar(this::pagarComCartao);
	}

	@Quando("tento pagar sem ter feito uma reserva")
	public void tentoPagarSemReserva() {
		mundo().tentar(() -> mundo().pedidoServico.pagarComCartao(new PedidoIdentificador("inexistente")));
	}

	@Dado("que o pedido foi pago com cartão e aprovado")
	public void pedidoFoiPagoEAprovado() {
		pagarComCartao();
		aprovar();
	}

	@Quando("o pedido é pago com cartão e aprovado")
	public void pedidoEPagoEAprovado() {
		pagarComCartao();
		aprovar();
	}

	@Dado("que o cartão foi recusado no primeiro pagamento")
	public void cartaoRecusadoNoPrimeiroPagamento() {
		pagarComCartao();
		recusar();
	}

	@Quando("o cartão é recusado")
	public void cartaoRecusado() {
		recusar();
	}

	@Quando("a aprovação do pagamento é notificada novamente")
	public void aprovacaoNotificadaNovamente() {
		aprovar();
	}

	@Quando("tento aprovar o pagamento do pedido")
	public void tentoAprovar() {
		mundo().tentar(this::aprovar);
	}

	@Quando("tento aprovar o pagamento do pedido como comprador")
	public void tentoAprovarComoComprador() {
		mundo().tentar(() -> atualizar(mundo().pedidoServico.aprovarPagamento(mundo().pedidoAtual)));
	}

	@Entao("o pagamento é rejeitado porque a reserva está vencida")
	public void pagamentoReservaVencida() {
		rejeitada(IllegalStateException.class, Pedido.RESERVA_VENCIDA);
	}

	@Entao("o pagamento é rejeitado porque não existe reserva vigente")
	public void pagamentoSemReserva() {
		assertInstanceOf(AgregadoInexistenteExcecao.class, mundo().excecao);
	}

	@Entao("o pagamento é rejeitado porque o ingresso {int} não possui titular")
	public void pagamentoSemTitular(int ingresso) {
		rejeitada(IllegalStateException.class, String.format(Pedido.TITULAR_AUSENTE_MODELO, ingresso));
	}

	@Entao("a aprovação é rejeitada porque o pedido não está aguardando aprovação")
	public void aprovacaoRejeitada() {
		rejeitada(IllegalStateException.class, Pedido.NAO_AGUARDA_APROVACAO);
	}

	// PIX

	private void gerarCobrancaPix() {
		atualizar(mundo().pedidoServico.gerarCobrancaPix(mundo().pedidoAtual));
	}

	private void confirmarPix() {
		atualizar(mundo().comoSistema(() -> mundo().pedidoServico.confirmarPix(mundo().pedidoAtual)));
	}

	@Dado("que gerei a cobrança PIX")
	public void gereiCobrancaPix() {
		gerarCobrancaPix();
	}

	@Quando("gero a cobrança PIX")
	public void geroCobrancaPix() {
		gerarCobrancaPix();
	}

	@Quando("o pagamento PIX é confirmado")
	public void pagamentoPixConfirmado() {
		confirmarPix();
	}

	@Quando("tento confirmar o pagamento PIX")
	public void tentoConfirmarPix() {
		mundo().tentar(this::confirmarPix);
	}

	@Entao("a confirmação é rejeitada porque não existe cobrança PIX gerada")
	public void confirmacaoRejeitada() {
		rejeitada(IllegalStateException.class, Pedido.SEM_COBRANCA_PIX);
	}

	// Emissão

	@Entao("nenhum ingresso é emitido")
	public void nenhumIngressoEmitido() {
		assertTrue(mundo().pedido().getIngressos().stream().allMatch(i -> i.getCodigoValidacao().isEmpty()));
	}

	@Entao("são emitidos {int} ingressos")
	public void saoEmitidos(int quantidade) {
		assertEquals(quantidade,
				mundo().pedido().getIngressos().stream().filter(i -> i.getCodigoValidacao().isPresent()).count());
	}

	@Entao("continuam emitidos apenas {int} ingresso")
	public void continuamEmitidos(int quantidade) {
		saoEmitidos(quantidade);
	}

	@Entao("o ingresso emitido para {string} possui código de validação")
	public void ingressoPossuiCodigo(String titular) {
		var ingresso = mundo().pedido().getIngressos().stream()
				.filter(i -> i.getTitular().orElseThrow().getNome().equals(titular)).findFirst().orElseThrow();
		assertTrue(ingresso.getCodigoValidacao().isPresent());
	}

	@Entao("os códigos de validação dos ingressos são diferentes")
	public void codigosDiferentes() {
		var codigos = mundo().pedido().getIngressos().stream().map(i -> i.getCodigoValidacao().orElseThrow())
				.toList();
		assertEquals(codigos.size(), new HashSet<>(codigos).size());
	}

	@Entao("as {int} unidades do lote {string} passam de reservadas para vendidas")
	public void unidadesPassamParaVendidas(int unidades, String lote) {
		assertEquals(SituacaoPedido.APROVADO, mundo().pedido().getSituacao());
		assertEquals(unidades, mundo().comprometidas(lote));
	}

	@Entao("o lote {string} continua com {int} unidade vendida")
	public void loteContinuaComUmaVendida(String lote, int unidades) {
		assertEquals(SituacaoPedido.APROVADO, mundo().pedido().getSituacao());
		assertEquals(unidades, mundo().comprometidas(lote));
	}

	// Acesso

	@Quando("eu busco o pedido")
	public void buscoPedido() {
		atualizar(mundo().pedidoServico.buscar(mundo().pedidoAtual));
	}

	@Quando("eu tento buscar o pedido")
	public void tentoBuscarPedido() {
		mundo().tentar(this::buscoPedido);
	}

	@Entao("o pedido encontrado possui {int} ingresso")
	public void pedidoEncontrado(int ingressos) {
		assertEquals(ingressos, mundo().resultadoPedido.getIngressos().size());
	}
}
