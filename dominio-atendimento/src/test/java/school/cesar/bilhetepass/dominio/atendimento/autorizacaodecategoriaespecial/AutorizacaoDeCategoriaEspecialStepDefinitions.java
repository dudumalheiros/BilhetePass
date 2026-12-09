package school.cesar.bilhetepass.dominio.atendimento.autorizacaodecategoriaespecial;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

import dev.sauloaraujo.d5.framework.dominio.spi.*;
import io.cucumber.java.pt.*;
import school.cesar.bilhetepass.dominio.atendimento.autorizacaodecategoriaespecial.spi.IAutorizacaoDeCategoriaEspecialRepositorio;
import school.cesar.bilhetepass.dominio.atendimento.chamado.EventoIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.chamado.spi.IEquipeConsulta;
import school.cesar.bilhetepass.dominio.vendas.pedido.*;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.*;

public class AutorizacaoDeCategoriaEspecialStepDefinitions {
	private static final Instant INICIO = Instant.parse("2027-03-01T00:00:00Z");
	private static final Instant FIM = Instant.parse("2027-03-10T18:00:00Z");
	private static final String MEIA = AutorizacaoDeCategoriaEspecialServico.MEIA_ENTRADA;
	private final EventoIdentificador jazz = new EventoIdentificador("Jazz");
	private final IAutorizacaoDeCategoriaEspecialRepositorio repositorio = mock(IAutorizacaoDeCategoriaEspecialRepositorio.class);
	private final IEquipeConsulta equipe = mock(IEquipeConsulta.class);
	private final ISegurancaServico seguranca = mock(ISegurancaServico.class);
	private final IEventoConsulta eventos = mock(IEventoConsulta.class);
	private final IPedidoRepositorio pedidos = mock(IPedidoRepositorio.class);
	private final ICategoriaEspecialConsulta categorias = mock(ICategoriaEspecialConsulta.class);
	private final Map<AutorizacaoIdentificador, AutorizacaoDeCategoriaEspecial> registros = new LinkedHashMap<>();
	private final List<Pedido> reservas = new ArrayList<>();
	private final AutorizacaoDeCategoriaEspecialServico servico = AutorizacaoDeCategoriaEspecialServico.criar(
			seguranca, repositorio, equipe, Clock.fixed(INICIO, ZoneOffset.UTC));
	private String usuario = "Ana";
	private EventoIdentificador evento = jazz;
	private String categoria = MEIA;
	private String comprovante = "documento de Ana";
	private AutorizacaoIdentificador id;
	private AutorizacaoDeCategoriaEspecial consulta;
	private LoteVenda lote;

	@Dado("que o Jazz já terminou")
	public void encerrarJazz() {
		when(repositorio.terminoDoEventoPublicado(jazz)).thenReturn(INICIO.minusSeconds(1));
	}

	@Dado("que Ana escolheu a categoria {string} no Jazz")
	public void escolherCategoria(String outra) {
		categoria = outra;
	}

	@Então("a solicitação é recusada com a mensagem {string}")
	public void conferirRecusa(String mensagem) {
		var erro = assertThrows(RuntimeException.class, this::solicitar);
		assertEquals(mensagem, erro.getMessage());
		verify(repositorio, never()).incluir(any());
	}

	@Então("o organizador não consegue enviar uma solicitação")
	public void impedirSolicitacaoDoOrganizador() {
		when(seguranca.possuiAutorizacao("ADMINISTRADOR")).thenReturn(true);
		assertThrows(NaoAutorizadoExcecao.class, () -> servico.solicitar(jazz, MEIA, comprovante));
		verify(repositorio, never()).incluir(any());
	}

	private void solicitar() {
		usuario = "Ana";
		id = servico.solicitar(evento, categoria, comprovante).identificador().orElseThrow();
	}

	private void aprovar() {
		usuario = "Lia";
		servico.aprovar(id, INICIO, FIM);
	}

	private AutorizacaoDeCategoriaEspecial atual() {
		return registros.get(id);
	}

	private void configurarLote(String nomeEvento, int vagas) {
		var eventoVenda = new school.cesar.bilhetepass.dominio.vendas.pedido.EventoIdentificador(nomeEvento);
		lote = new LoteVenda(new LoteIdentificador("Pista"), eventoVenda, vagas, new Dinheiro(BigDecimal.valueOf(80)),
				INICIO.minusSeconds(1), FIM.plusSeconds(3600));
		when(eventos.buscarLote(lote.getIdentificador())).thenReturn(lote);
		when(eventos.buscarSituacao(eventoVenda)).thenReturn(SituacaoEvento.PUBLICADO);
	}

	private int livres() {
		return lote.livres(reservas.stream().mapToInt(p -> p.getIngressos().size()).sum(), 0);
	}

	private void reservar(Instant instante) {
		usuario = "Ana";
		var vendas = new PedidoServico(seguranca, pedidos, eventos, categorias, mock(IOfertaFilaConsulta.class),
				mock(IEquipeEntradaConsulta.class), mock(IContatoUsuarioConsulta.class), Clock.fixed(instante, ZoneOffset.UTC));
		vendas.reservar(List.of(new SelecaoIngresso(lote.getIdentificador(), 1, Optional.of(MEIA))));
	}

	private void configurarConsultas() {
		when(seguranca.getUsuario()).thenAnswer(i -> usuario);
		when(seguranca.possuiAutorizacao("USUARIO")).thenReturn(true);
		when(equipe.atendeEvento("Lia", jazz)).thenReturn(true);
		when(repositorio.incluir(any())).thenAnswer(i -> {
			AutorizacaoDeCategoriaEspecial a = i.getArgument(0);
			var chave = new AutorizacaoIdentificador("S" + (registros.size() + 1));
			var salva = new AutorizacaoDeCategoriaEspecial(Optional.of(chave), a.evento(), a.comprador(), a.categoria(),
					a.referenciaComprovante(), a.decisao());
			registros.put(chave, salva);
			return salva;
		});
		when(repositorio.terminoDoEventoPublicado(any())).thenReturn(FIM);
		when(repositorio.buscarPorIdentificador(any())).thenAnswer(i -> registros.get((AutorizacaoIdentificador)i.getArgument(0)));
		doAnswer(i -> {
			AutorizacaoDeCategoriaEspecial a = i.getArgument(0);
			registros.put(a.identificador().orElseThrow(), a);
			return null;
		}).when(repositorio).alterar(any());
		when(categorias.possuiAutorizacao(anyString(), anyString(), any(), any())).thenAnswer(i ->
				registros.values().stream().anyMatch(a -> a.comprador().equals(i.getArgument(0))
						&& a.categoria().equals(i.getArgument(1)) && a.evento().toString().equals(i.getArgument(2).toString())
						&& a.vigente(i.getArgument(3))));
		when(pedidos.incluir(any())).thenAnswer(i -> {
			Pedido pedido = i.getArgument(0);
			reservas.add(pedido);
			return pedido;
		});
	}

	@Dado("que Jazz e Rock oferecem meia-entrada mediante comprovação")
	public void prepararEventos() {
		configurarConsultas();
	}

	@Dado("que Ana selecionou meia-entrada no Jazz e anexou seu comprovante")
	public void preencherSolicitacao() {
		evento = jazz;
		categoria = MEIA;
		comprovante = "documento de Ana";
	}

	@Quando("Ana envia a solicitação")
	public void enviar() {
		solicitar();
	}

	@Então("a solicitação de Ana para meia-entrada no Jazz entra em análise")
	public void conferirEmAnalise() {
		assertEquals("Ana", atual().comprador());
		assertEquals(jazz, atual().evento());
		assertEquals(MEIA, atual().categoria());
		assertTrue(atual().decisao().isEmpty());
	}

	@Dado("que Ana selecionou meia-entrada e anexou seu comprovante sem escolher evento")
	public void omitirEvento() {
		evento = null;
	}

	@Quando("Ana tenta enviar a solicitação")
	public void tentarEnviar() {
		if (evento == null) {
			assertThrows(NullPointerException.class, this::solicitar);
		} else {
			assertThrows(IllegalArgumentException.class, this::solicitar);
		}
	}

	@Então("nenhuma solicitação entra em análise")
	public void verificarSemSolicitacao() {
		assertTrue(registros.isEmpty());
		verify(repositorio, never()).incluir(any());
	}

	@Dado("que Ana selecionou meia-entrada no Jazz sem anexar comprovação")
	public void omitirComprovante() {
		comprovante = "";
	}

	@Dado("que Ana selecionou Jazz e anexou seu comprovante sem escolher categoria")
	public void omitirCategoria() {
		categoria = "";
	}

	@Dado("que Ana possui uma solicitação em análise no Jazz")
	public void solicitacaoPendente() {
		solicitar();
	}

	@Quando("Bruno tenta consultar a solicitação de Ana como comprador")
	public void tentarConsultarComoBruno() {
		usuario = "Bruno";
		assertThrows(NaoAutorizadoExcecao.class, () -> servico.buscar(id));
	}

	@Então("Bruno não obtém os dados da solicitação nem o comprovante")
	public void conferirAcessoNegado() {
		assertFalse(servico.criarAutorizacoes(Optional.of(id)).getBuscar());
	}

	@Dado("que Ana tem meia-entrada aprovada para o Jazz com vencimento às 18h de 10 de março")
	public void solicitacaoAprovada() {
		solicitar();
		aprovar();
	}

	@Quando("Ana consulta sua solicitação")
	public void consultar() {
		usuario = "Ana";
		consulta = servico.buscar(id);
	}

	@Então("ela vê o evento Jazz, a categoria meia-entrada, a aprovação e esse vencimento")
	public void conferirDetalhes() {
		assertEquals(jazz, consulta.evento());
		assertEquals(MEIA, consulta.categoria());
		assertEquals(FIM, consulta.decisao().orElseThrow().vigencia().orElseThrow().vencimento());
	}

	@Dado("que a solicitação de Ana para meia-entrada no Jazz está em análise sob responsabilidade de Lia")
	public void enviarParaAnalise() {
		solicitar();
	}

	@Quando("Lia aprova a solicitação para o período de 1 a 10 de março")
	public void aprovarPeriodo() {
		aprovar();
	}

	@Então("a decisão identifica Lia e autoriza Ana para meia-entrada no Jazz pelo período aprovado")
	public void conferirAprovacao() {
		assertEquals("Lia", atual().decisao().orElseThrow().responsavel());
		assertEquals("Ana", atual().comprador());
		assertEquals(jazz, atual().evento());
		assertEquals(MEIA, atual().categoria());
		assertTrue(atual().vigente(INICIO));
		assertFalse(atual().vigente(FIM));
	}

	@Dado("que Lia pode analisar o comprovante de Ana para o Jazz")
	public void designarAnalise() {
		solicitar();
	}

	@Quando("Lia recusa a comprovação pelo motivo documento ilegível")
	public void recusarDocumento() {
		usuario = "Lia";
		servico.recusar(id, "documento ilegível");
	}

	@Então("Ana pode consultar a recusa e o motivo documento ilegível")
	public void conferirRecusa() {
		usuario = "Ana";
		assertEquals(Optional.of("documento ilegível"), servico.buscar(id).decisao().orElseThrow().motivoRecusa());
	}

	@Dado("que Lia já recusou a solicitação de Ana para o Jazz")
	public void recusaAnterior() {
		solicitar();
		recusarDocumento();
	}

	@Quando("outro atendente autorizado tenta aprovar a mesma solicitação")
	public void tentarMudarDecisao() {
		usuario = "Rui";
		when(equipe.atendeEvento("Rui", jazz)).thenReturn(true);
		assertThrows(IllegalStateException.class, () -> servico.aprovar(id, INICIO, FIM));
	}

	@Então("a solicitação conserva a recusa e Lia como responsável")
	public void preservarDecisao() {
		assertEquals("Lia", atual().decisao().orElseThrow().responsavel());
		conferirRecusa();
	}

	@Dado("que a comprovação de Ana está em análise")
	public void aguardarDecisao() {
		solicitar();
	}

	@Quando("Ana tenta aprovar sua própria solicitação como compradora")
	public void tentarAutoaprovar() {
		assertThrows(NaoAutorizadoExcecao.class, () -> servico.aprovar(id, INICIO, FIM));
	}

	@Então("a solicitação permanece em análise sem autorização concedida")
	public void conferirPendente() {
		assertTrue(atual().decisao().isEmpty());
		assertFalse(atual().vigente(INICIO));
	}

	@Dado("que a autorização de Ana para meia-entrada no Jazz vence em 10 de março às 18h")
	public void configurarVencimento() {
		solicitacaoAprovada();
		configurarLote("Jazz", 1);
	}

	@Quando("Ana tenta uma nova reserva dessa categoria nesse evento exatamente às 18h")
	public void reservarNoVencimento() {
		var erro = assertThrows(IllegalStateException.class, () -> reservar(FIM));
		assertTrue(erro.getMessage().contains(MEIA));
	}

	@Então("a reserva é recusada por falta de autorização vigente")
	public void conferirReservaVencida() {
		verify(categorias).possuiAutorizacao("Ana", MEIA, lote.getEvento(), FIM);
		assertTrue(reservas.isEmpty());
	}

	@Dado("que a solicitação anterior de Ana para o Jazz foi recusada")
	public void prepararReenvio() {
		recusaAnterior();
	}

	@Quando("Ana envia uma nova comprovação completa para o Jazz")
	public void reenviar() {
		comprovante = "novo comprovante";
		solicitar();
	}

	@Então("a nova solicitação entra em análise e a recusa anterior permanece no histórico")
	public void conferirHistorico() {
		assertEquals(2, registros.size());
		assertEquals(Optional.of("documento ilegível"), registros.values().iterator().next().decisao().orElseThrow().motivoRecusa());
		assertEquals("novo comprovante", atual().referenciaComprovante());
		assertTrue(atual().decisao().isEmpty());
	}

	@Dado("que Ana tem autorização vigente para meia-entrada no Jazz e o Rock tem vagas livres")
	public void prepararOutroEvento() {
		solicitacaoAprovada();
		configurarLote("Rock", 1);
	}

	@Quando("Ana tenta reservar meia-entrada no Rock usando sua autorização do Jazz")
	public void reservarNoRock() {
		var erro = assertThrows(IllegalStateException.class, () -> reservar(INICIO));
		assertTrue(erro.getMessage().contains(MEIA));
	}

	@Então("a reserva é recusada e o saldo do Rock é preservado")
	public void preservarSaldo() {
		verify(categorias).possuiAutorizacao("Ana", MEIA, lote.getEvento(), INICIO);
		assertTrue(reservas.isEmpty());
		assertEquals(1, livres());
	}

	@Dado("que Ana tem autorização vigente para meia-entrada no Jazz e o lote vigente do evento publicado tem uma vaga livre")
	public void prepararJazz() {
		solicitacaoAprovada();
		configurarLote("Jazz", 1);
	}

	@Quando("Ana reserva uma meia-entrada nesse lote")
	public void reservarNoJazz() {
		reservar(INICIO);
	}

	@Então("a reserva é aceita e consome a vaga livre")
	public void conferirReserva() {
		assertEquals(1, reservas.size());
		assertEquals(lote.getEvento(), reservas.getFirst().getEvento());
		assertEquals(0, livres());
	}

	@Dado("que o Jazz possui três vagas livres e Ana aguarda decisão")
	public void prepararTresVagas() {
		configurarLote("Jazz", 3);
		solicitar();
	}

	@Quando("a equipe aprova a solicitação de Ana")
	public void concederAutorizacao() {
		aprovar();
	}

	@Então("o Jazz mantém as três vagas e Ana não recebe ingresso nem cupom")
	public void conferirSemConsumo() {
		assertTrue(atual().vigente(INICIO));
		assertEquals(3, livres());
		verifyNoInteractions(pedidos);
		assertTrue(reservas.isEmpty());
	}
}
