package school.cesar.bilhetepass.dominio.financeiro.repasse;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.pt.*;
import school.cesar.bilhetepass.dominio.Autorizacao;
import school.cesar.bilhetepass.dominio.Dinheiro;
import school.cesar.bilhetepass.dominio.financeiro.repasse.spi.*;

public class RepasseStepDefinitions {
	private static final String EVENTO = "Jazz";
	private static final Instant AGORA = Instant.parse("2027-03-10T18:00:00Z");
	private final IRepasseRepositorio repasses = mock(IRepasseRepositorio.class);
	private final IEventoFinanceiroConsulta eventos = mock(IEventoFinanceiroConsulta.class);
	private final IGatewayRepasse gateway = mock(IGatewayRepasse.class);
	private final ISegurancaServico seguranca = mock(ISegurancaServico.class);
	private final Clock relogio = Clock.fixed(AGORA, ZoneOffset.UTC);
	private final RepasseServico servico = new RepasseServico(seguranca, repasses, eventos, gateway, relogio);
	private final Map<RepasseIdentificador, Repasse> banco = new LinkedHashMap<>();
	private String usuario = "Lia";
	private boolean administrador;
	private Repasse atual;
	private Throwable falha;

	private void configurar() {
		when(seguranca.getUsuario()).thenAnswer(i -> usuario);
		when(seguranca.possuiAutorizacao(anyString()))
				.thenAnswer(i -> administrador && i.getArgument(0).equals(Autorizacao.ADMINISTRADOR.name()));
		when(eventos.integraEquipe(anyString(), anyString())).thenAnswer(i -> i.getArgument(0).equals("Lia"));
		when(eventos.integraAlgumaEquipe(anyString())).thenAnswer(i -> i.getArgument(0).equals("Lia"));
		when(gateway.transferir(anyString(), any())).thenReturn("SIM-0001");
		when(repasses.existeAtivo(anyString())).thenAnswer(i -> banco.values().stream().anyMatch(Repasse::ativo));
		when(repasses.incluir(any())).thenAnswer(i -> {
			Repasse r = i.getArgument(0);
			var id = new RepasseIdentificador("R" + (banco.size() + 1));
			var salvo = new Repasse(Optional.of(id), r.evento(), r.organizador(), r.chavePix(), r.bruto(), r.taxa(),
					r.liquido(), r.situacao(), r.solicitadoEm(), r.decididoEm(), r.responsavel(), r.protocolo(),
					r.motivoRecusa());
			banco.put(id, salvo);
			return salvo;
		});
		when(repasses.buscarPorIdentificador(any())).thenAnswer(i -> banco.get((RepasseIdentificador) i.getArgument(0)));
		doAnswer(i -> {
			Repasse r = i.getArgument(0);
			banco.put(r.identificador().orElseThrow(), r);
			return null;
		}).when(repasses).alterar(any());
	}

	private void terminouHaDias(long dias) {
		when(eventos.termino(EVENTO)).thenReturn(Optional.of(LocalDateTime.ofInstant(AGORA, ZoneOffset.UTC).minusDays(dias)));
	}

	private void arrecadou(String valor) {
		when(eventos.arrecadacao(EVENTO)).thenReturn(new Dinheiro(new BigDecimal(valor)));
	}

	private void tentar(Runnable acao) {
		falha = null;
		try {
			acao.run();
		} catch (RuntimeException e) {
			falha = e;
		}
	}

	private RepasseIdentificador alvo() {
		return banco.keySet().iterator().next();
	}

	private Repasse salvo() {
		return banco.get(alvo());
	}

	@Dado("que Lia integra a equipe do evento Jazz, encerrado há 5 dias, com R$ 1.000,00 arrecadados")
	public void evento() {
		configurar();
		terminouHaDias(5);
		arrecadou("1000.00");
	}

	@E("que Ada é a administradora financeira")
	public void administradora() {
		// O perfil de administrador é aplicado quando Ada age.
	}

	@Quando("Lia solicita o repasse do Jazz para a chave PIX {string}")
	public void solicitar(String chave) {
		usuario = "Lia";
		administrador = false;
		tentar(() -> atual = servico.solicitar(EVENTO, chave));
	}

	@Então("o repasse fica solicitado em nome de Lia")
	public void conferirSolicitado() {
		assertNull(falha);
		assertEquals(Repasse.Situacao.SOLICITADO, atual.situacao());
		assertEquals("Lia", atual.organizador());
	}

	@Quando("Rui, que não integra a equipe, solicita o repasse do Jazz")
	public void solicitarSemEquipe() {
		usuario = "Rui";
		tentar(() -> servico.solicitar(EVENTO, "rui@exemplo.com"));
	}

	@Então("a solicitação é recusada por falta de autorização")
	public void conferirNaoAutorizado() {
		assertInstanceOf(NaoAutorizadoExcecao.class, falha);
	}

	@Dado("que o Jazz terminou há {int} dias")
	public void terminou(int dias) {
		terminouHaDias(dias);
	}

	@Então("a solicitação é recusada porque a carência de 3 dias não terminou")
	public void conferirCarencia() {
		assertInstanceOf(IllegalStateException.class, falha);
		assertTrue(banco.isEmpty());
	}

	@Então("o repasse apresenta bruto de {int}, taxa de {int} e líquido de {int}")
	public void conferirValores(int bruto, int taxa, int liquido) {
		assertNull(falha);
		assertEquals(0, BigDecimal.valueOf(bruto).compareTo(atual.bruto().getValor()));
		assertEquals(0, BigDecimal.valueOf(taxa).compareTo(atual.taxa().getValor()));
		assertEquals(0, BigDecimal.valueOf(liquido).compareTo(atual.liquido().getValor()));
	}

	@Dado("que o Jazz não teve vendas aprovadas")
	public void semVendas() {
		arrecadou("0.00");
	}

	@Então("a solicitação é recusada porque não há arrecadação")
	public void conferirSemArrecadacao() {
		assertInstanceOf(IllegalArgumentException.class, falha);
	}

	@Dado("que Lia já solicitou o repasse do Jazz")
	public void jaSolicitou() {
		solicitar("lia@exemplo.com");
		assertNull(falha);
	}

	@Quando("Lia solicita novamente o repasse do Jazz")
	public void solicitarDeNovo() {
		solicitar("lia@exemplo.com");
	}

	@Então("a solicitação é recusada porque já existe repasse ativo")
	public void conferirAtivo() {
		assertInstanceOf(IllegalStateException.class, falha);
		assertEquals(1, banco.size());
	}

	@Quando("Ada paga o repasse")
	public void pagar() {
		usuario = "Ada";
		administrador = true;
		servico.pagar(alvo());
	}

	@Então("o repasse fica pago com o protocolo {string} e o valor líquido é transferido")
	public void conferirPago(String protocolo) {
		assertEquals(Repasse.Situacao.PAGO, salvo().situacao());
		assertEquals(Optional.of(protocolo), salvo().protocolo());
		assertEquals(Optional.of("Ada"), salvo().responsavel());
		verify(gateway).transferir(eq("lia@exemplo.com"), argThat(d -> d.getValor().compareTo(new BigDecimal("900")) == 0));
	}

	@Quando("Lia tenta pagar o próprio repasse")
	public void pagarSemPerfil() {
		usuario = "Lia";
		administrador = false;
		tentar(() -> servico.pagar(alvo()));
	}

	@Quando("Lia, mesmo sendo administradora, tenta pagar o próprio repasse")
	public void pagarSendoAdministradoraDaEquipe() {
		usuario = "Lia";
		administrador = true;
		tentar(() -> servico.pagar(alvo()));
	}

	@Então("a análise é recusada por falta de autorização")
	public void conferirAnaliseNegada() {
		assertInstanceOf(NaoAutorizadoExcecao.class, falha);
		assertEquals(Repasse.Situacao.SOLICITADO, salvo().situacao());
	}

	@Quando("Ada recusa o repasse com o motivo {string}")
	public void recusar(String motivo) {
		usuario = "Ada";
		administrador = true;
		servico.recusar(alvo(), motivo);
	}

	@Então("o repasse fica recusado com o motivo {string}")
	public void conferirRecusado(String motivo) {
		assertEquals(Repasse.Situacao.RECUSADO, salvo().situacao());
		assertEquals(Optional.of(motivo), salvo().motivoRecusa());
	}

	@E("que Ada recusou o repasse com o motivo {string}")
	public void jaRecusou(String motivo) {
		recusar(motivo);
	}

	@E("que Ada pagou o repasse")
	public void jaPagou() {
		pagar();
	}

	@Quando("Ada tenta recusar o repasse pago")
	public void recusarPago() {
		usuario = "Ada";
		administrador = true;
		tentar(() -> servico.recusar(alvo(), "Tentativa tardia"));
	}

	@Então("a análise é recusada porque o repasse já foi analisado")
	public void conferirJaAnalisado() {
		assertInstanceOf(IllegalStateException.class, falha);
		assertEquals(Repasse.Situacao.PAGO, salvo().situacao());
	}
}
