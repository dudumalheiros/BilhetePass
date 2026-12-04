package school.cesar.bilhetepass.dominio.atendimento.chamado;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;
import school.cesar.bilhetepass.dominio.Autorizacao;
import school.cesar.bilhetepass.dominio.Dinheiro;
import school.cesar.bilhetepass.dominio.atendimento.chamado.spi.IChamadoRepositorio;
import school.cesar.bilhetepass.dominio.atendimento.chamado.spi.IEquipeConsulta;
import school.cesar.bilhetepass.dominio.atendimento.chamado.spi.IEventoConsulta;
import school.cesar.bilhetepass.dominio.atendimento.chamado.spi.IPedidoConsulta;
import school.cesar.bilhetepass.dominio.atendimento.chamado.spi.IPedidoReembolso;

public final class ChamadoStepDefinitions {
	private static final class RelogioMutavel extends Clock {
		private Instant instante = Instant.parse("2027-01-10T12:00:00Z");

		@Override
		public ZoneId getZone() {
			return ZoneOffset.UTC;
		}

		@Override
		public Clock withZone(ZoneId zona) {
			return this;
		}

		@Override
		public Instant instant() {
			return instante;
		}
	}

	private static final class Pedido {
		private final Dinheiro valor;
		private final String comprador;
		private final String evento;
		private SituacaoPedido situacao;
		private final List<String> ingressos = new ArrayList<>();

		private Pedido(Dinheiro valor, String comprador, String evento, SituacaoPedido situacao) {
			this.valor = valor;
			this.comprador = comprador;
			this.evento = evento;
			this.situacao = situacao;
		}
	}

	private final Map<String, Chamado> chamados = new HashMap<>();
	private final Map<String, Pedido> pedidos = new HashMap<>();
	private final Map<String, LocalDate> eventos = new HashMap<>();
	private final Set<String> eventosCancelados = new HashSet<>();
	private final Map<String, List<Dinheiro>> estornos = new HashMap<>();
	private final Set<String> ingressosInvalidos = new HashSet<>();
	private final Map<String, Set<String>> equipe = new HashMap<>();

	private final RelogioMutavel relogio = new RelogioMutavel();
	private final ISegurancaServico segurancaServico = mock(ISegurancaServico.class);
	private final IChamadoRepositorio repositorio = mock(IChamadoRepositorio.class);
	private final IPedidoConsulta pedidoConsulta = mock(IPedidoConsulta.class);
	private final IPedidoReembolso pedidoReembolso = mock(IPedidoReembolso.class);
	private final IEventoConsulta eventoConsulta = mock(IEventoConsulta.class);
	private final IEquipeConsulta equipeConsulta = mock(IEquipeConsulta.class);
	private final ChamadoServico servico = new ChamadoServico(segurancaServico, repositorio, pedidoConsulta,
			pedidoReembolso, eventoConsulta, equipeConsulta, relogio);

	private Chamado resultadoAbertura;
	private Chamado resultadoBusca;
	private RuntimeException excecaoCapturada;

	public ChamadoStepDefinitions() {
		when(repositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> chamados.containsKey(chamada.getArgument(0).toString()));

		when(repositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> {
			ChamadoIdentificador identificador = chamada.getArgument(0);
			var chamado = chamados.get(identificador.toString());
			if (chamado == null) {
				throw new AgregadoInexistenteExcecao(
						String.format(ChamadoServico.IDENTIFICADOR_INEXISTENTE_MODELO, identificador));
			}
			return chamado;
		});

		when(repositorio.incluir(any())).thenAnswer(chamada -> {
			Chamado chamado = chamada.getArgument(0);
			gravar(chamado);
			return chamado;
		});

		doAnswer(chamada -> {
			gravar(chamada.getArgument(0));
			return null;
		}).when(repositorio).alterar(any());

		when(repositorio.existeReembolsoEmAnalise(any())).thenAnswer(chamada -> {
			var pedido = chamada.getArgument(0).toString();
			return chamados.values().stream().anyMatch(candidato -> candidato.getTipo() == TipoChamado.REEMBOLSO
					&& candidato.getPedido().toString().equals(pedido) && !candidato.decidido());
		});

		when(pedidoConsulta.existe(any())).thenAnswer(chamada -> pedidos.containsKey(chamada.getArgument(0).toString()));
		when(pedidoConsulta.buscarComprador(any()))
				.thenAnswer(chamada -> pedidos.get(chamada.getArgument(0).toString()).comprador);
		when(pedidoConsulta.buscarValor(any()))
				.thenAnswer(chamada -> pedidos.get(chamada.getArgument(0).toString()).valor);
		when(pedidoConsulta.buscarEvento(any()))
				.thenAnswer(chamada -> new EventoIdentificador(pedidos.get(chamada.getArgument(0).toString()).evento));
		when(pedidoConsulta.buscarSituacao(any())).thenAnswer(chamada -> {
			var pedido = pedidos.get(chamada.getArgument(0).toString());
			return eventosCancelados.contains(pedido.evento) ? SituacaoPedido.CANCELADO : pedido.situacao;
		});

		when(eventoConsulta.buscarData(any())).thenAnswer(chamada -> eventos.get(chamada.getArgument(0).toString()));

		when(equipeConsulta.atendeEvento(any(), any())).thenAnswer(chamada -> equipe
				.getOrDefault(chamada.getArgument(0).toString(), Set.of()).contains(chamada.getArgument(1).toString()));

		doAnswer(chamada -> {
			estornos.computeIfAbsent(chamada.getArgument(0).toString(), chave -> new ArrayList<>())
					.add(chamada.getArgument(1));
			return null;
		}).when(pedidoReembolso).registrarEstorno(any(), any());

		doAnswer(chamada -> {
			ingressosInvalidos.addAll(pedidos.get(chamada.getArgument(0).toString()).ingressos);
			return null;
		}).when(pedidoReembolso).invalidarIngressos(any());
	}

	private void gravar(Chamado chamado) {
		chamados.put(chamado.getIdentificador().orElseThrow().toString(), chamado);
	}

	private static TipoChamado tipo(String rotulo) {
		return "reembolso".equals(rotulo) ? TipoChamado.REEMBOLSO : TipoChamado.DUVIDA;
	}

	private static Optional<MotivoReembolso> motivo(String rotulo) {
		return "reembolso".equals(rotulo) ? Optional.of(MotivoReembolso.IMPOSSIBILIDADE_DE_COMPARECIMENTO)
				: Optional.empty();
	}

	@Quando("eu abro o chamado {string} de assunto {string} e tipo {string} sobre o pedido {string} com o texto {string}")
	public void eu_abro_o_chamado_com_assunto(String identificador, String assunto, String rotulo, String pedido,
			String texto) {
		abrirCom(identificador, assunto, tipo(rotulo), motivo(rotulo), pedido, texto);
	}

	@Quando("eu abro o chamado {string} de assunto {string} e tipo {string} com motivo {string} sobre o pedido {string} com o texto {string}")
	public void eu_abro_o_chamado_com_motivo(String identificador, String assunto, String rotulo, String motivo,
			String pedido, String texto) {
		abrirCom(identificador, assunto, tipo(rotulo), Optional.of(MotivoReembolso.valueOf(motivo)), pedido, texto);
	}

	@Quando("eu tento abrir o chamado {string} de assunto {string} e tipo {string} com motivo {string} sobre o pedido {string} com o texto {string}")
	public void eu_tento_abrir_o_chamado_com_motivo(String identificador, String assunto, String rotulo,
			String motivo, String pedido, String texto) {
		abrirCom(identificador, assunto, tipo(rotulo), Optional.of(MotivoReembolso.valueOf(motivo)), pedido, texto);
	}

	private void abrirCom(String identificador, String assunto, TipoChamado tipo, Optional<MotivoReembolso> motivo,
			String pedido, String texto) {
		try {
			resultadoAbertura = servico.abrir(new ChamadoIdentificador(identificador),
					new PedidoIdentificador(pedido), assunto, tipo, motivo, texto);
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	@Entao("o chamado de identificador {string} tem assunto {string}")
	public void o_chamado_tem_assunto(String identificador, String assunto) {
		assertEquals(assunto, chamados.get(identificador).getAssunto());
	}

	@Entao("o chamado de identificador {string} tem motivo {string}")
	public void o_chamado_tem_motivo(String identificador, String motivo) {
		assertEquals(MotivoReembolso.valueOf(motivo), chamados.get(identificador).getMotivo().orElseThrow());
	}

	@Entao("a operação é recusada com a mensagem {string}")
	public void a_operacao_e_recusada(String mensagem) {
		assertNotNull(excecaoCapturada);
		assertEquals(mensagem, excecaoCapturada.getMessage());
	}

	@Dado("que hoje é {string}")
	public void que_hoje_e(String data) {
		relogio.instante = LocalDate.parse(data).atStartOfDay(ZoneOffset.UTC).toInstant();
	}

	@Dado("que não existe nenhum chamado cadastrado")
	public void que_nao_existe_nenhum_chamado_cadastrado() {
		chamados.clear();
	}

	@Dado("que existe o evento {string} na data {string}")
	public void que_existe_o_evento(String evento, String data) {
		eventos.put(evento, LocalDate.parse(data));
	}

	@Dado("que o evento {string} foi cancelado")
	public void que_o_evento_foi_cancelado(String evento) {
		eventosCancelados.add(evento);
		pedidos.values().stream().filter(pedido -> pedido.evento.equals(evento))
				.forEach(pedido -> pedido.situacao = SituacaoPedido.CANCELADO);
	}

	@Dado("que existe o pedido pago {string} de valor {string} do comprador {string} no evento {string}")
	public void que_existe_o_pedido_pago(String pedido, String valor, String comprador, String evento) {
		registrarPedido(pedido, valor, comprador, evento, SituacaoPedido.PAGO);
	}

	@Dado("que existe o pedido pendente {string} de valor {string} do comprador {string} no evento {string}")
	public void que_existe_o_pedido_pendente(String pedido, String valor, String comprador, String evento) {
		registrarPedido(pedido, valor, comprador, evento, SituacaoPedido.PENDENTE);
	}

	@Dado("que existe o pedido cancelado {string} de valor {string} do comprador {string} no evento {string}")
	public void que_existe_o_pedido_cancelado(String pedido, String valor, String comprador, String evento) {
		registrarPedido(pedido, valor, comprador, evento, SituacaoPedido.CANCELADO);
	}

	private void registrarPedido(String pedido, String valor, String comprador, String evento,
			SituacaoPedido situacao) {
		pedidos.put(pedido, new Pedido(new Dinheiro(new BigDecimal(valor)), comprador, evento, situacao));
	}

	@Dado("que o pedido {string} tem os ingressos {string} e {string}")
	public void que_o_pedido_tem_os_ingressos(String pedido, String primeiro, String segundo) {
		pedidos.get(pedido).ingressos.addAll(List.of(primeiro, segundo));
	}

	@Dado("que sou o comprador {string}")
	public void que_sou_o_comprador(String comprador) {
		when(segurancaServico.getUsuario()).thenReturn(comprador);
		when(segurancaServico.possuiAutorizacao(Autorizacao.USUARIO.name())).thenReturn(true);
		when(segurancaServico.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())).thenReturn(false);
	}

	@Dado("que sou um atendente do evento {string}")
	public void que_sou_um_atendente_do_evento(String evento) {
		when(segurancaServico.getUsuario()).thenReturn("atendente");
		when(segurancaServico.possuiAutorizacao(Autorizacao.USUARIO.name())).thenReturn(false);
		when(segurancaServico.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())).thenReturn(true);
		equipe.computeIfAbsent("atendente", chave -> new HashSet<>()).add(evento);
	}

	@Dado("que existe o chamado {string} de tipo {string} sobre o pedido {string} do comprador {string}")
	public void que_existe_o_chamado(String identificador, String rotulo, String pedido, String comprador) {
		gravar(criar(identificador, rotulo, pedido, comprador, SituacaoChamado.ABERTO));
	}

	@Dado("que existe o chamado encerrado {string} de tipo {string} sobre o pedido {string} do comprador {string}")
	public void que_existe_o_chamado_encerrado(String identificador, String rotulo, String pedido, String comprador) {
		gravar(criar(identificador, rotulo, pedido, comprador, SituacaoChamado.ENCERRADO));
	}

	private Chamado criar(String identificador, String rotulo, String pedido, String comprador,
			SituacaoChamado situacao) {
		return new Chamado(new ChamadoIdentificador(identificador), new PedidoIdentificador(pedido),
				new EventoIdentificador(pedidos.get(pedido).evento), comprador, "Assunto de " + rotulo, tipo(rotulo),
				motivo(rotulo), Optional.of(situacao), Optional.empty(), Optional.empty(), Optional.empty(),
				Optional.empty(), relogio.instant(), Optional.empty());
	}

	@Dado("que abri o chamado {string} de tipo {string} sobre o pedido {string} com o texto {string}")
	public void que_abri_o_chamado(String identificador, String rotulo, String pedido, String texto) {
		abrir(identificador, rotulo, pedido, texto);
		excecaoCapturada = null;
	}

	@Dado("que o reembolso do chamado {string} foi aprovado")
	public void que_o_reembolso_foi_aprovado(String identificador) {
		aprovar(identificador);
		excecaoCapturada = null;
	}

	@Quando("eu abro o chamado {string} de tipo {string} sobre o pedido {string} com o texto {string}")
	public void eu_abro_o_chamado(String identificador, String rotulo, String pedido, String texto) {
		abrir(identificador, rotulo, pedido, texto);
	}

	@Quando("eu tento abrir o chamado {string} de tipo {string} sobre o pedido {string} com o texto {string}")
	public void eu_tento_abrir_o_chamado(String identificador, String rotulo, String pedido, String texto) {
		abrir(identificador, rotulo, pedido, texto);
	}

	private void abrir(String identificador, String rotulo, String pedido, String texto) {
		try {
			resultadoAbertura = servico.abrir(new ChamadoIdentificador(identificador),
					new PedidoIdentificador(pedido), "Assunto de " + rotulo, tipo(rotulo), motivo(rotulo), texto);
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	@Quando("eu busco o chamado de identificador {string}")
	public void eu_busco_o_chamado(String identificador) {
		buscar(identificador);
	}

	@Quando("eu tento buscar o chamado de identificador {string}")
	public void eu_tento_buscar_o_chamado(String identificador) {
		buscar(identificador);
	}

	private void buscar(String identificador) {
		try {
			resultadoBusca = servico.buscar(new ChamadoIdentificador(identificador));
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	@Quando("eu respondo o chamado {string} com o texto {string}")
	public void eu_respondo_o_chamado(String identificador, String texto) {
		responder(identificador, texto);
	}

	@Quando("eu tento responder o chamado {string} com o texto {string}")
	public void eu_tento_responder_o_chamado(String identificador, String texto) {
		responder(identificador, texto);
	}

	private void responder(String identificador, String texto) {
		try {
			servico.responder(new ChamadoIdentificador(identificador), texto);
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	@Quando("eu encerro o chamado {string} com a resolução {string}")
	public void eu_encerro_o_chamado(String identificador, String resolucao) {
		encerrar(identificador, resolucao);
	}

	@Quando("eu tento encerrar o chamado {string} com a resolução {string}")
	public void eu_tento_encerrar_o_chamado(String identificador, String resolucao) {
		encerrar(identificador, resolucao);
	}

	private void encerrar(String identificador, String resolucao) {
		try {
			servico.encerrar(new ChamadoIdentificador(identificador), resolucao);
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	@Quando("eu aprovo o reembolso do chamado {string}")
	public void eu_aprovo_o_reembolso(String identificador) {
		aprovar(identificador);
	}

	@Quando("eu tento aprovar o reembolso do chamado {string}")
	public void eu_tento_aprovar_o_reembolso(String identificador) {
		aprovar(identificador);
	}

	private void aprovar(String identificador) {
		try {
			servico.aprovarReembolso(new ChamadoIdentificador(identificador));
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	@Quando("eu recuso o reembolso do chamado {string} com a justificativa {string}")
	public void eu_recuso_o_reembolso(String identificador, String justificativa) {
		recusar(identificador, justificativa);
	}

	@Quando("eu tento recusar o reembolso do chamado {string} com a justificativa {string}")
	public void eu_tento_recusar_o_reembolso(String identificador, String justificativa) {
		recusar(identificador, justificativa);
	}

	private void recusar(String identificador, String justificativa) {
		try {
			servico.recusarReembolso(new ChamadoIdentificador(identificador), justificativa);
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	@Entao("o chamado é aberto com sucesso")
	public void o_chamado_e_aberto_com_sucesso() {
		assertNull(excecaoCapturada);
		assertNotNull(resultadoAbertura);
	}

	@Entao("a resposta é registrada com sucesso")
	public void a_resposta_e_registrada_com_sucesso() {
		assertNull(excecaoCapturada);
	}

	@Entao("o encerramento é realizado com sucesso")
	public void o_encerramento_e_realizado_com_sucesso() {
		assertNull(excecaoCapturada);
	}

	@Entao("o reembolso é aprovado com sucesso")
	public void o_reembolso_e_aprovado_com_sucesso() {
		assertNull(excecaoCapturada);
	}

	@Entao("o reembolso é recusado com sucesso")
	public void o_reembolso_e_recusado_com_sucesso() {
		assertNull(excecaoCapturada);
	}

	@Entao("o chamado de identificador {string} passa a existir")
	public void o_chamado_passa_a_existir(String identificador) {
		assertTrue(chamados.containsKey(identificador));
	}

	@Entao("o chamado de identificador {string} está na situação {string}")
	public void o_chamado_esta_na_situacao(String identificador, String situacao) {
		assertEquals(situacao.toUpperCase(), chamados.get(identificador).getSituacao().name());
	}

	@Entao("o chamado de identificador {string} tem tipo {string}")
	public void o_chamado_tem_tipo(String identificador, String rotulo) {
		assertEquals(tipo(rotulo), chamados.get(identificador).getTipo());
	}

	@Entao("o chamado de identificador {string} tem resolução {string}")
	public void o_chamado_tem_resolucao(String identificador, String resolucao) {
		assertEquals(Optional.of(resolucao), chamados.get(identificador).getResolucao());
	}

	@Entao("o chamado encontrado tem tipo {string} e situação {string}")
	public void o_chamado_encontrado_tem(String rotulo, String situacao) {
		assertEquals(tipo(rotulo), resultadoBusca.getTipo());
		assertEquals(situacao.toUpperCase(), resultadoBusca.getSituacao().name());
	}

	@Entao("a busca é rejeitada por falta de autorização")
	public void a_busca_e_rejeitada_por_falta_de_autorizacao() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}

	@Entao("a resposta é rejeitada por falta de autorização")
	public void a_resposta_e_rejeitada_por_falta_de_autorizacao() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}

	@Entao("a decisão é rejeitada por falta de autorização")
	public void a_decisao_e_rejeitada_por_falta_de_autorizacao() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}

	@Entao("a abertura é rejeitada porque não existe pedido com o identificador {string}")
	public void a_abertura_e_rejeitada_por_pedido_inexistente(String pedido) {
		assertNotNull(excecaoCapturada);
		assertEquals(String.format(ChamadoServico.PEDIDO_INEXISTENTE_MODELO, pedido), excecaoCapturada.getMessage());
	}

	@Entao("a abertura é rejeitada porque o pedido {string} não pertence ao comprador {string}")
	public void a_abertura_e_rejeitada_por_outro_comprador(String pedido, String comprador) {
		assertNotNull(excecaoCapturada);
		assertEquals(String.format(ChamadoServico.PEDIDO_DE_OUTRO_MODELO, pedido, comprador),
				excecaoCapturada.getMessage());
	}

	@Entao("a abertura é rejeitada porque o pedido {string} não está pago")
	public void a_abertura_e_rejeitada_por_pedido_nao_pago(String pedido) {
		assertNotNull(excecaoCapturada);
		assertEquals(String.format(ChamadoServico.PEDIDO_NAO_PAGO_MODELO, pedido), excecaoCapturada.getMessage());
	}

	@Entao("a abertura é rejeitada porque o pedido {string} está cancelado")
	public void a_abertura_e_rejeitada_por_pedido_cancelado(String pedido) {
		assertNotNull(excecaoCapturada);
		assertEquals(String.format(ChamadoServico.PEDIDO_CANCELADO_MODELO, pedido), excecaoCapturada.getMessage());
	}

	@Entao("a abertura é rejeitada porque já existe um chamado de reembolso em análise sobre o pedido {string}")
	public void a_abertura_e_rejeitada_por_reembolso_em_analise(String pedido) {
		assertNotNull(excecaoCapturada);
		assertEquals(String.format(ChamadoServico.REEMBOLSO_EM_ANALISE_MODELO, pedido), excecaoCapturada.getMessage());
	}

	@Entao("o encerramento é rejeitado porque o chamado {string} já está encerrado")
	public void o_encerramento_e_rejeitado_por_ja_encerrado(String identificador) {
		assertNotNull(excecaoCapturada);
		assertEquals(String.format(Chamado.JA_ENCERRADO_MODELO, identificador), excecaoCapturada.getMessage());
	}

	@Entao("a decisão é rejeitada porque o chamado {string} não é de reembolso")
	public void a_decisao_e_rejeitada_por_nao_reembolso(String identificador) {
		assertNotNull(excecaoCapturada);
		assertEquals(String.format(Chamado.NAO_E_REEMBOLSO_MODELO, identificador), excecaoCapturada.getMessage());
	}

	@Entao("a decisão é rejeitada porque o chamado {string} já foi decidido")
	public void a_decisao_e_rejeitada_por_ja_decidido(String identificador) {
		assertNotNull(excecaoCapturada);
		assertEquals(String.format(Chamado.JA_DECIDIDO_MODELO, identificador), excecaoCapturada.getMessage());
	}

	@Entao("o pedido {string} continua na situação {string}")
	public void o_pedido_continua_na_situacao(String pedido, String situacao) {
		assertEquals(situacao.toUpperCase(), pedidos.get(pedido).situacao.name());
	}

	@Entao("o pedido {string} não tem nenhum estorno")
	public void o_pedido_nao_tem_nenhum_estorno(String pedido) {
		assertTrue(estornos.getOrDefault(pedido, List.of()).isEmpty());
	}

	@Entao("o pedido {string} tem um estorno de {string}")
	public void o_pedido_tem_um_estorno_de(String pedido, String valor) {
		var lista = estornos.getOrDefault(pedido, List.of());
		assertEquals(1, lista.size());
		assertEquals(new Dinheiro(new BigDecimal(valor)), lista.get(0));
	}

	@Entao("o pedido {string} tem exatamente {string} estorno")
	public void o_pedido_tem_exatamente_estornos(String pedido, String quantidade) {
		assertEquals(Integer.parseInt(quantidade), estornos.getOrDefault(pedido, List.of()).size());
	}

	@Entao("o ingresso {string} está inválido")
	public void o_ingresso_esta_invalido(String ingresso) {
		assertTrue(ingressosInvalidos.contains(ingresso));
	}

	@Entao("o ingresso {string} continua válido")
	public void o_ingresso_continua_valido(String ingresso) {
		assertFalse(ingressosInvalidos.contains(ingresso));
	}
}
