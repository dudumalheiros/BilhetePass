package school.cesar.bilhetepass.dominio.espacos.locacao;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.*;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.pt.*;
import school.cesar.bilhetepass.dominio.Dinheiro;
import school.cesar.bilhetepass.dominio.espacos.locacao.spi.*;

public class LocacaoStepDefinitions {
	private static final String ESPACO = "TC";
	private final ILocacaoRepositorio locacoes = mock(ILocacaoRepositorio.class);
	private final IEspacoConsulta espacos = mock(IEspacoConsulta.class);
	private final IGatewayPagamento gateway = mock(IGatewayPagamento.class);
	private final ISegurancaServico seguranca = mock(ISegurancaServico.class);
	private Instant agora = Instant.parse("2027-03-10T15:00:00Z");
	private final Clock relogio = new Clock() {
		@Override
		public ZoneId getZone() {
			return ZoneOffset.UTC;
		}

		@Override
		public Clock withZone(ZoneId zone) {
			return this;
		}

		@Override
		public Instant instant() {
			return agora;
		}
	};
	private final LocacaoServico servico = new LocacaoServico(seguranca, locacoes, espacos, gateway, relogio);
	private final Map<LocacaoIdentificador, Locacao> banco = new LinkedHashMap<>();
	private String usuario = "Ana";
	private LocalDateTime reservadoInicio;
	private LocalDateTime reservadoFim;
	private Locacao atual;
	private LocacaoIdentificador alvo;
	private Throwable falha;

	private static LocalDateTime em(int dia, int hora) {
		return LocalDateTime.of(2027, 3, dia, hora, 0);
	}

	private void configurar() {
		when(seguranca.getUsuario()).thenAnswer(i -> usuario);
		when(seguranca.possuiAutorizacao(anyString())).thenReturn(false);
		when(gateway.cobrar(any(), any())).thenReturn("PAG-0001");
		when(locacoes.existeConflito(anyString(), any(), any(), any())).thenAnswer(i -> {
			LocalDateTime inicio = i.getArgument(1), fim = i.getArgument(2);
			boolean fixo = reservadoInicio != null && inicio.isBefore(reservadoFim) && fim.isAfter(reservadoInicio);
			return fixo || banco.values().stream().anyMatch(l -> l.situacao() != Locacao.Situacao.CANCELADA
					&& inicio.isBefore(l.fim()) && fim.isAfter(l.inicio()));
		});
		when(locacoes.incluir(any())).thenAnswer(i -> {
			Locacao l = i.getArgument(0);
			var id = new LocacaoIdentificador("L" + (banco.size() + 1));
			var salva = new Locacao(Optional.of(id), l.espaco(), l.locatario(), l.finalidade(), l.publico(),
					l.inicio(), l.fim(), l.valor(), l.situacao(), l.solicitadaEm(), l.forma(), l.protocolo(),
					l.reembolso());
			banco.put(id, salva);
			return salva;
		});
		when(locacoes.buscarPorIdentificador(any())).thenAnswer(i -> banco.get((LocacaoIdentificador) i.getArgument(0)));
		doAnswer(i -> {
			Locacao l = i.getArgument(0);
			banco.put(l.identificador().orElseThrow(), l);
			return null;
		}).when(locacoes).alterar(any());
	}

	private void tentar(Runnable acao) {
		falha = null;
		try {
			acao.run();
		} catch (RuntimeException e) {
			falha = e;
		}
	}

	private void solicitar(int publico, int dia, int de, int ate) {
		usuario = "Ana";
		tentar(() -> {
			atual = servico.solicitar(ESPACO, "Show beneficente", publico, em(dia, de), em(dia, ate));
			alvo = atual.identificador().orElseThrow();
		});
	}

	private Locacao salva() {
		return banco.get(alvo);
	}

	@Dado("que o Teatro Central comporta {int} pessoas e custa R$ {int} por hora")
	public void espaco(int capacidade, int valorHora) {
		configurar();
		when(espacos.buscar(ESPACO)).thenReturn(Optional.of(new IEspacoConsulta.Espaco(ESPACO, "Teatro Central",
				"Recife", capacidade, new Dinheiro(BigDecimal.valueOf(valorHora)))));
	}

	@E("que hoje é 10 de março de 2027 às 15h")
	public void hoje() {
		agora = Instant.parse("2027-03-10T15:00:00Z");
	}

	@Quando("Ana solicita o Teatro Central para {int} pessoas em {int} de março das {int}h às {int}h")
	public void solicitarEspaco(int publico, int dia, int de, int ate) {
		solicitar(publico, dia, de, ate);
	}

	@Então("a locação fica aguardando pagamento em nome de Ana")
	public void conferirAguardando() {
		assertNull(falha);
		assertEquals(Locacao.Situacao.AGUARDANDO_PAGAMENTO, salva().situacao());
		assertEquals("Ana", salva().locatario());
	}

	@Então("a solicitação é recusada porque o público excede a capacidade")
	public void conferirCapacidade() {
		assertInstanceOf(IllegalArgumentException.class, falha);
		assertTrue(banco.isEmpty());
	}

	@Então("a solicitação é recusada porque falta antecedência")
	public void conferirAntecedencia() {
		assertInstanceOf(IllegalArgumentException.class, falha);
		assertTrue(banco.isEmpty());
	}

	@Então("a solicitação é recusada porque a duração é inválida")
	public void conferirDuracao() {
		assertInstanceOf(IllegalArgumentException.class, falha);
		assertTrue(banco.isEmpty());
	}

	@Então("o valor da locação é de {int} reais")
	public void conferirValor(int valor) {
		assertNull(falha);
		assertEquals(0, BigDecimal.valueOf(valor).compareTo(salva().valor().getValor()));
	}

	@Dado("que o Teatro Central já está reservado em {int} de março das {int}h às {int}h")
	public void jaReservado(int dia, int de, int ate) {
		reservadoInicio = em(dia, de);
		reservadoFim = em(dia, ate);
	}

	@Então("a solicitação é recusada porque o espaço está reservado")
	public void conferirConflito() {
		assertInstanceOf(IllegalStateException.class, falha);
		assertTrue(banco.isEmpty());
	}

	@Dado("que Ana solicitou o Teatro Central em {int} de março das {int}h às {int}h")
	public void jaSolicitou(int dia, int de, int ate) {
		solicitar(200, dia, de, ate);
		assertNull(falha);
	}

	@E("que se passaram {int} minutos")
	public void passaram(int minutos) {
		agora = agora.plusSeconds(minutos * 60L);
	}

	@Quando("Ana paga a locação por PIX")
	public void pagar() {
		usuario = "Ana";
		tentar(() -> servico.pagar(alvo, Locacao.FormaPagamento.PIX));
	}

	@Então("a locação fica confirmada com o protocolo {string}")
	public void conferirConfirmada(String protocolo) {
		assertNull(falha);
		assertEquals(Locacao.Situacao.CONFIRMADA, salva().situacao());
		assertEquals(Optional.of(protocolo), salva().protocolo());
		assertEquals(Optional.of(Locacao.FormaPagamento.PIX), salva().forma());
	}

	@Então("o pagamento é recusado porque o prazo expirou")
	public void conferirPrazo() {
		assertInstanceOf(IllegalStateException.class, falha);
		assertEquals(Locacao.Situacao.AGUARDANDO_PAGAMENTO, salva().situacao());
	}

	@Quando("Bruno tenta pagar a locação por PIX")
	public void pagarOutro() {
		usuario = "Bruno";
		tentar(() -> servico.pagar(alvo, Locacao.FormaPagamento.PIX));
	}

	@Então("o pagamento é recusado por falta de autorização")
	public void conferirNaoAutorizado() {
		assertInstanceOf(NaoAutorizadoExcecao.class, falha);
		assertEquals(Locacao.Situacao.AGUARDANDO_PAGAMENTO, salva().situacao());
	}

	@Dado("que Ana confirmou o Teatro Central em {int} de março das {int}h às {int}h")
	public void jaConfirmou(int dia, int de, int ate) {
		jaSolicitou(dia, de, ate);
		pagar();
		assertNull(falha);
	}

	@Quando("Ana cancela a locação com {int} dias de antecedência")
	public void cancelarComDias(int dias) {
		agora = salva().inicio().minusDays(dias).toInstant(ZoneOffset.UTC);
		usuario = "Ana";
		servico.cancelar(alvo);
	}

	@Quando("Ana cancela a locação com {int} dia de antecedência")
	public void cancelarComUmDia(int dias) {
		cancelarComDias(dias);
	}

	@Então("a locação é cancelada com reembolso de {int} reais")
	public void conferirReembolso(int valor) {
		assertEquals(Locacao.Situacao.CANCELADA, salva().situacao());
		assertEquals(0, BigDecimal.valueOf(valor).compareTo(salva().reembolso().getValor()));
	}
}
