package school.cesar.bilhetepass.dominio.eventos.evento;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.function.UnaryOperator;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.*;
import io.cucumber.java.pt.*;
import school.cesar.bilhetepass.dominio.Dinheiro;
import school.cesar.bilhetepass.dominio.eventos.compra.CompraDaOferta;
import school.cesar.bilhetepass.dominio.eventos.evento.spi.*;

public class OfertaDeIngressosStepDefinitions {
	private static final LocalDateTime INICIO = LocalDateTime.of(2027, 3, 1, 0, 0);
	private static final Periodo VIGENCIA = new Periodo(INICIO, INICIO.plusDays(9));
	private final EventoIdentificador jazz = new EventoIdentificador("Jazz");
	private final LocalIdentificador local = new LocalIdentificador("Casa de Jazz");
	private final LoteIdentificador a = new LoteIdentificador("A");
	private final LoteIdentificador b = new LoteIdentificador("B");
	private final CupomCodigo codigo = new CupomCodigo("JAZZ10");
	private final IEventoRepositorio eventos = mock(IEventoRepositorio.class);
	private final ILocalConsulta locais = mock(ILocalConsulta.class);
	private final IMovimentacaoOferta movimento = mock(IMovimentacaoOferta.class);
	private final ISegurancaServico seguranca = mock(ISegurancaServico.class);
	private final OfertaDeIngressosServico ofertas = new OfertaDeIngressosServico(seguranca, eventos, movimento, locais);
	private final CompraDaOferta compra = new CompraDaOferta();
	private final List<String> titularesCortesia = new ArrayList<>();
	private Evento evento;
	private int vagas;
	private String usuario = "Lia";

	private Evento eventoComCupons(List<Cupom> cupons) {
		return new Evento(jazz, "Jazz", "", CategoriaEvento.SHOW, ClassificacaoEtaria.LIVRE, local, INICIO.plusDays(12),
				INICIO.plusDays(13), Optional.empty(), Optional.empty(), Optional.of(cupons));
	}

	private void tipoPista() {
		ofertas.cadastrarTipo(jazz, new TipoIngresso("Pista", "Pista"));
	}

	private Lote criarLote(LoteIdentificador id, int quantidade, int preco, Periodo periodo) {
		return Lote.doTipo("Pista", id, id.toString(), quantidade, new Dinheiro(BigDecimal.valueOf(preco)), periodo);
	}

	private void prepararLote(int quantidade) {
		tipoPista();
		ofertas.cadastrarLote(jazz, criarLote(a, quantidade, 80, VIGENCIA));
	}

	private Lote lote(LoteIdentificador id) {
		return evento.getLotes().stream().filter(l -> l.getIdentificador().equals(Optional.of(id))).findFirst().orElseThrow();
	}

	private Cupom percentual(int limite, int usos) {
		return new Cupom(codigo, TipoDesconto.PERCENTUAL, Optional.empty(), Optional.of(BigDecimal.TEN),
				limite, Optional.of(usos), VIGENCIA);
	}

	private Cupom campanha() {
		return evento.getCupons().getFirst();
	}

	private void cota(int limite, int capacidadeLivre) {
		ofertas.definirCota(jazz, limite);
		vagas = capacidadeLivre;
	}

	private void prepararCompra(String eventoCupom, String campanha, int usos) {
		prepararLote(20);
		compra.reservar(lote(a));
		compra.disponibilizarCupom(eventoCupom, campanha, usos);
		assertEquals(0, BigDecimal.valueOf(80).compareTo(compra.total()));
	}

	private void configurarMovimento() {
		doAnswer(i -> {
			UnaryOperator<Evento> comando = i.getArgument(1);
			evento = comando.apply(evento);
			return null;
		}).when(movimento).alterarOferta(eq(jazz), any());
		when(movimento.vagasDisponiveis(jazz)).thenAnswer(i -> vagas);
		doAnswer(i -> {
			UnaryOperator<Evento> consumirCota = i.getArgument(2);
			evento = consumirCota.apply(evento);
			titularesCortesia.add((String)i.getArgument(1));
			vagas--;
			return null;
		}).when(movimento).emitirCortesia(eq(jazz), anyString(), any());
	}

	@Dado("que Lia organiza o evento Jazz em um local com capacidade para 100 pessoas")
	public void prepararJazz() {
		evento = eventoComCupons(List.of());
		when(seguranca.getUsuario()).thenAnswer(i -> usuario);
		when(movimento.organiza("Lia", jazz)).thenReturn(true);
		when(locais.buscarCapacidade(local)).thenReturn(100);
		when(eventos.buscarPorIdentificador(jazz)).thenAnswer(i -> evento);
		configurarMovimento();
	}

	@Dado("que Lia cadastrou o tipo Pista no Jazz")
	public void cadastrarPista() {
		tipoPista();
	}

	@Quando("Lia adiciona ao tipo Pista o lote A com 30 vagas a R$ 50 e vendas de 1 a 10 de março")
	public void adicionarLote() {
		ofertas.cadastrarLote(jazz, criarLote(a, 30, 50, VIGENCIA));
	}

	@Então("a consulta da oferta do Jazz exibe o lote A em Pista com os valores informados")
	public void conferirLote() {
		var salvo = ofertas.consultar(jazz).getLotes().getFirst();
		assertEquals(Optional.of(a), salvo.getIdentificador());
		assertEquals("Pista", salvo.getCodigoTipo());
		assertEquals(30, salvo.getQuantidade());
		assertEquals(new Dinheiro(BigDecimal.valueOf(50)), salvo.getPreco());
		assertEquals(VIGENCIA, salvo.getVigencia());
	}

	@Dado("que Rui organiza apenas o evento Rock e o lote A do Jazz tem 30 vagas")
	public void organizadorDoRock() {
		prepararLote(30);
		when(movimento.organiza("Rui", new EventoIdentificador("Rock"))).thenReturn(true);
	}

	@Quando("Rui tenta alterar a quantidade do lote A para 40")
	public void tentarAlterarComoRui() {
		usuario = "Rui";
		assertThrows(NaoAutorizadoExcecao.class, () -> ofertas.alterarLote(jazz, criarLote(a, 40, 80, VIGENCIA)));
	}

	@Então("a alteração é recusada e o lote continua com 30 vagas")
	public void conferirQuantidadeOriginal() {
		assertEquals(30, lote(a).getQuantidade());
	}

	@Dado("que o tipo Pista existe no Jazz")
	public void prepararTipo() {
		tipoPista();
	}

	@Quando("Lia tenta criar um lote cujo início e fim de venda são o mesmo instante")
	public void tentarPeriodoVazio() {
		assertThrows(IllegalArgumentException.class, () -> ofertas.cadastrarLote(jazz, criarLote(a, 10, 50, new Periodo(INICIO, INICIO))));
	}

	@Então("o lote não é cadastrado")
	public void conferirAusenciaDeLote() {
		assertTrue(evento.getLotes().isEmpty());
	}

	@Dado("que o lote A tem 20 vagas, das quais 8 estão vendidas, 5 reservadas e 2 em ofertas vigentes da fila")
	public void prepararComprometidas() {
		prepararLote(20);
		when(movimento.contarComprometidas(a)).thenReturn(8 + 5 + 2);
	}

	@Quando("Lia tenta reduzir a quantidade para 14")
	public void tentarReduzir() {
		assertThrows(IllegalStateException.class, () -> ofertas.alterarLote(jazz, criarLote(a, 14, 80, VIGENCIA)));
	}

	@Então("a redução é recusada e o lote mantém as 20 vagas")
	public void conferirVinteVagas() {
		assertEquals(20, lote(a).getQuantidade());
	}

	@Dado("que os lotes do Jazz somam 90 vagas")
	public void prepararCapacidade() {
		prepararLote(90);
	}

	@Quando("Lia tenta acrescentar um lote de 11 vagas")
	public void tentarExcederCapacidade() {
		assertThrows(IllegalStateException.class, () -> ofertas.cadastrarLote(jazz, criarLote(b, 11, 80, VIGENCIA)));
	}

	@Então("o novo lote é recusado e a oferta continua em 90 vagas")
	public void conferirCapacidade() {
		assertEquals(90, evento.somaDasQuantidadesDosLotes());
		assertEquals(1, evento.getLotes().size());
	}

	@Dado("que o lote A tem uma reserva válida até as 15h e ainda possui vagas livres")
	public void prepararReserva() {
		prepararLote(20);
		compra.reservar(lote(a));
		assertEquals(Instant.parse("2027-03-05T15:00:00Z"), compra.vencimento());
	}

	@Quando("Lia encerra o lote A às 14h50")
	public void encerrarLote() {
		ofertas.encerrarLote(jazz, a);
	}

	@Então("novas reservas são recusadas e a reserva anterior permanece válida até as 15h")
	public void conferirEncerramento() {
		assertTrue(lote(a).isEncerrado());
		assertThrows(IllegalStateException.class, () -> compra.reservar(lote(a)));
		assertEquals(Instant.parse("2027-03-05T15:00:00Z"), compra.vencimento());
	}

	@Dado("que o lote A possui uma reserva já expirada")
	public void prepararReservaExpirada() {
		prepararLote(20);
		when(movimento.possuiHistorico(a)).thenReturn(true);
	}

	@Quando("Lia tenta excluir o lote A")
	public void tentarExcluirComHistorico() {
		assertThrows(IllegalStateException.class, () -> ofertas.excluirLote(jazz, a));
	}

	@Então("a exclusão é recusada e o lote continua consultável")
	public void conservarLote() {
		assertEquals(Optional.of(a), lote(a).getIdentificador());
	}

	@Dado("que o único lote do tipo Pista nunca teve movimentação")
	public void prepararSemMovimento() {
		prepararLote(20);
	}

	@Quando("Lia exclui esse lote")
	public void excluirLote() {
		ofertas.excluirLote(jazz, a);
	}

	@Então("o tipo Pista fica sem lotes e pode ser excluído")
	public void excluirTipoVazio() {
		assertTrue(evento.getLotes().isEmpty());
		ofertas.excluirTipo(jazz, "Pista");
		assertTrue(evento.getTipos().isEmpty());
	}

	@Dado("que o tipo Pista contém o lote A")
	public void prepararTipoComLote() {
		prepararLote(20);
	}

	@Quando("Lia tenta excluir o tipo Pista")
	public void tentarExcluirTipo() {
		assertThrows(IllegalStateException.class, () -> ofertas.excluirTipo(jazz, "Pista"));
	}

	@Então("o tipo e o lote continuam cadastrados")
	public void conservarTipoELote() {
		assertEquals("Pista", evento.getTipos().getFirst().codigo());
		assertEquals("Pista", lote(a).getCodigoTipo());
	}

	@Dado("que o lote A tem 30 vagas, 20 comprometidas, e o lote B tem 40 vagas no Jazz")
	public void prepararRedistribuicao() {
		prepararLote(30);
		ofertas.cadastrarLote(jazz, criarLote(b, 40, 80, VIGENCIA));
		when(movimento.contarComprometidas(a)).thenReturn(20);
	}

	@Quando("Lia transfere 10 vagas do lote A para o B")
	public void transferirSaldo() {
		ofertas.redistribuir(jazz, a, b, 10);
	}

	@Então("o lote A fica com 20 vagas e o B com 50")
	public void conferirTransferencia() {
		assertEquals(20, lote(a).getQuantidade());
		assertEquals(50, lote(b).getQuantidade());
	}

	@Quando("Lia tenta transferir 11 vagas do lote A para o B")
	public void tentarTransferirAlemDoSaldo() {
		assertThrows(IllegalStateException.class, () -> ofertas.redistribuir(jazz, a, b, 11));
	}

	@Então("o lote A mantém 30 vagas e o B mantém 40")
	public void conferirSemTransferencia() {
		assertEquals(30, lote(a).getQuantidade());
		assertEquals(40, lote(b).getQuantidade());
	}

	private Cupom comVigencia(Periodo vigencia) {
		return new Cupom(codigo, TipoDesconto.PERCENTUAL, Optional.empty(), Optional.of(BigDecimal.TEN), 10,
				Optional.empty(), vigencia);
	}

	private void recusarValidade(Runnable acao) {
		var erro = assertThrows(IllegalArgumentException.class, acao::run);
		assertEquals(Evento.CUPOM_FORA_DO_PERIODO_DE_VENDAS, erro.getMessage());
	}

	@Dado("que o Jazz vende o lote A de 1 a 10 de março e termina em 14 de março")
	public void prepararPeriodoDeVendas() {
		tipoPista();
		ofertas.cadastrarLote(jazz, criarLote(a, 30, 50, VIGENCIA));
	}

	@Quando("Lia tenta cadastrar a campanha JAZZ10 válida até 15 de março")
	public void cadastrarCampanhaAposTermino() {
		recusarValidade(() -> ofertas.cadastrarCampanha(jazz, comVigencia(new Periodo(INICIO, INICIO.plusDays(14)))));
	}

	@Quando("Lia tenta cadastrar a campanha JAZZ10 válida a partir de 28 de fevereiro")
	public void cadastrarCampanhaAntesDasVendas() {
		recusarValidade(() -> ofertas.cadastrarCampanha(jazz, comVigencia(new Periodo(INICIO.minusDays(1), INICIO.plusDays(5)))));
	}

	@Quando("Lia tenta alterar a campanha JAZZ10 para valer até 15 de março")
	public void alterarCampanhaAposTermino() {
		recusarValidade(() -> ofertas.alterarCampanha(jazz, comVigencia(new Periodo(INICIO, INICIO.plusDays(14)))));
	}

	@Quando("Lia cadastra a campanha JAZZ10 válida de 1 a 14 de março")
	public void cadastrarCampanhaNoLimite() {
		ofertas.cadastrarCampanha(jazz, comVigencia(new Periodo(INICIO, INICIO.plusDays(13))));
	}

	@Quando("Lia cadastra a campanha JAZZ10 sem informar o período")
	public void cadastrarCampanhaSemPeriodo() {
		ofertas.cadastrarCampanha(jazz, comVigencia(ofertas.vigenciaDeCampanha(jazz, Optional.empty(), Optional.empty())));
	}

	@Quando("Lia cadastra a campanha JAZZ10 informando apenas o início em 5 de março")
	public void cadastrarCampanhaSomenteInicio() {
		ofertas.cadastrarCampanha(jazz,
				comVigencia(ofertas.vigenciaDeCampanha(jazz, Optional.of(INICIO.plusDays(4)), Optional.empty())));
	}

	@Então("a campanha JAZZ10 vale de {int} a 10 de março")
	public void conferirVigenciaPadrao(int dia) {
		assertEquals(new Periodo(INICIO.withDayOfMonth(dia), VIGENCIA.getFim()), campanha().getVigencia());
	}

	@Então("a campanha sem período é recusada porque o Jazz ainda não tem lotes")
	public void recusarCampanhaSemLotes() {
		var erro = assertThrows(IllegalArgumentException.class,
				() -> ofertas.vigenciaDeCampanha(jazz, Optional.empty(), Optional.empty()));
		assertEquals(Evento.CUPOM_SEM_PERIODO_DE_VENDAS, erro.getMessage());
	}

	@Então("o Jazz não possui campanhas")
	public void conferirSemCampanhas() {
		assertTrue(ofertas.consultar(jazz).getCupons().isEmpty());
	}

	@Então("a campanha JAZZ10 continua válida até 10 de março")
	public void conferirVigenciaOriginal() {
		assertEquals(VIGENCIA, campanha().getVigencia());
	}

	@Então("a campanha JAZZ10 é cadastrada")
	public void conferirCampanhaCadastrada() {
		assertEquals(codigo, campanha().getIdentificador().orElseThrow());
	}

	@Dado("que o Jazz já possui a campanha JAZZ10 com desconto de 10%")
	public void prepararCampanha() {
		ofertas.cadastrarCampanha(jazz, percentual(10, 0));
	}

	@Quando("Lia tenta cadastrar no Jazz outra campanha JAZZ10 com desconto de R$ 5")
	public void tentarDuplicarCodigo() {
		var fixo = new Cupom(codigo, TipoDesconto.VALOR, Optional.of(new Dinheiro(BigDecimal.valueOf(5))), Optional.empty(), 10, Optional.empty(), VIGENCIA);
		assertThrows(IllegalStateException.class, () -> ofertas.cadastrarCampanha(jazz, fixo));
	}

	@Então("somente a campanha original de 10% é encontrada")
	public void conferirCampanhaOriginal() {
		assertEquals(1, evento.getCupons().size());
		assertEquals(TipoDesconto.PERCENTUAL, campanha().getTipoDesconto());
		assertEquals(Optional.of(BigDecimal.TEN), campanha().getPercentualDesconto());
	}

	@Dado("que JAZZ10 tem limite de 10 usos e já foi usado 4 vezes")
	public void prepararUtilizacoes() {
		evento = eventoComCupons(List.of(percentual(10, 4)));
	}

	@Quando("Lia tenta reduzir o limite para 3")
	public void tentarReduzirLimite() {
		assertThrows(IllegalArgumentException.class, () -> ofertas.alterarCampanha(jazz, percentual(3, 0)));
	}

	@Então("o limite continua em 10 e os 4 usos são preservados")
	public void conferirLimite() {
		assertEquals(10, campanha().getLimiteDeUsos());
		assertEquals(4, campanha().getUsos());
	}

	@Dado("que a campanha JAZZ10 teve 4 usos")
	public void campanhaEmUso() {
		prepararUtilizacoes();
	}

	@Quando("Lia desativa a campanha")
	public void desativar() {
		ofertas.desativarCampanha(jazz, codigo);
	}

	@Então("a campanha deixa de aceitar novos usos e conserva os 4 anteriores")
	public void conferirDesativacao() {
		assertThrows(IllegalStateException.class, () -> campanha().registrarUso(INICIO.plusDays(1)));
		assertFalse(campanha().isAtivo());
		assertEquals(4, campanha().getUsos());
	}

	@Dado("que há um pedido do Jazz de R$ 80 e um cupom vigente e ativo do Jazz de 10% com usos disponíveis")
	public void pedidoComCupomJazz() {
		prepararCompra("Jazz", "JAZZ10", 3);
	}

	@Quando("o comprador aplica esse cupom ao pedido")
	public void aplicarCupom() {
		compra.aplicar("JAZZ10");
	}

	@Então("o total do pedido passa a R$ 72")
	public void conferirDesconto() {
		assertEquals(0, BigDecimal.valueOf(72).compareTo(compra.total()));
	}

	@Dado("que um pedido do Jazz totaliza R$ 80 e o cupom ROCK10 tem 3 usos disponíveis exclusivamente no Rock")
	public void pedidoComCupomRock() {
		prepararCompra("Rock", "ROCK10", 3);
	}

	@Quando("o comprador tenta aplicar ROCK10 ao pedido")
	public void tentarCupomIncompativel() {
		assertThrows(AgregadoInexistenteExcecao.class, () -> compra.aplicar("ROCK10"));
	}

	@Então("o total permanece em R$ 80 e o cupom conserva os 3 usos")
	public void conferirPedidoOriginal() {
		assertEquals(0, BigDecimal.valueOf(80).compareTo(compra.total()));
		assertEquals(3, compra.usosDisponiveis());
	}

	@Dado("que há uma vaga disponível no Jazz e duas cortesias na cota")
	public void prepararUltimaVaga() {
		cota(2, 1);
	}

	@Quando("Lia emite uma cortesia para Ana")
	public void emitir() {
		ofertas.emitirCortesia(jazz, "Ana");
	}

	@Então("Ana recebe um ingresso gratuito do Jazz, a cota passa a uma cortesia e as vagas disponíveis passam a zero")
	public void conferirEmissao() {
		assertEquals(List.of("Ana"), titularesCortesia);
		assertEquals(1, evento.getCortesiasEmitidas());
		assertEquals(1, evento.getCotaCortesias() - evento.getCortesiasEmitidas());
		assertEquals(0, vagas);
	}

	@Dado("que o Jazz tem duas cortesias na cota e nenhuma vaga disponível")
	public void prepararSemVaga() {
		cota(2, 0);
	}

	@Quando("Lia tenta emitir uma cortesia para Ana")
	public void tentarEmitir() {
		assertThrows(IllegalStateException.class, () -> ofertas.emitirCortesia(jazz, "Ana"));
	}

	@Então("nenhum ingresso é emitido e a cota permanece em duas cortesias")
	public void conferirCotaPreservada() {
		assertTrue(titularesCortesia.isEmpty());
		assertEquals(0, evento.getCortesiasEmitidas());
		assertEquals(2, evento.getCotaCortesias());
	}

	@Quando("Lia tenta emitir uma cortesia para si mesma")
	public void emitirParaSiMesma() {
		var erro = assertThrows(IllegalArgumentException.class, () -> ofertas.emitirCortesia(jazz, "Lia"));
		assertEquals(OfertaDeIngressosServico.CORTESIA_PARA_SI_MESMO, erro.getMessage());
	}

	@Dado("que o Jazz tem três vagas disponíveis e cota de cortesias esgotada")
	public void prepararSemCota() {
		cota(0, 3);
	}

	@Então("nenhum ingresso é emitido e as três vagas permanecem disponíveis")
	public void conferirVagasPreservadas() {
		assertTrue(titularesCortesia.isEmpty());
		assertEquals(0, evento.getCortesiasEmitidas());
		assertEquals(3, vagas);
	}
}
