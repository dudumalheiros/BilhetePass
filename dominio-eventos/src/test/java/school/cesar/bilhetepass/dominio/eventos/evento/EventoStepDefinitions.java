package school.cesar.bilhetepass.dominio.eventos.evento;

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
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import dev.sauloaraujo.d5.framework.dominio.AgregadoExistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;
import school.cesar.bilhetepass.dominio.Autorizacao;
import school.cesar.bilhetepass.dominio.Dinheiro;
import school.cesar.bilhetepass.dominio.eventos.evento.spi.IEventoRepositorio;
import school.cesar.bilhetepass.dominio.eventos.evento.spi.ILocalConsulta;
import school.cesar.bilhetepass.dominio.eventos.evento.spi.IPedidoCancelamento;

public final class EventoStepDefinitions {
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
		private final String lote;
		private final List<String> ingressos;

		private Pedido(Dinheiro valor, String lote, List<String> ingressos) {
			this.valor = valor;
			this.lote = lote;
			this.ingressos = ingressos;
		}
	}

	private final Map<String, Evento> eventos = new HashMap<>();
	private final Map<String, Integer> locais = new HashMap<>();
	private final Map<String, Pedido> pedidos = new HashMap<>();
	private final Map<String, List<Dinheiro>> estornos = new HashMap<>();
	private final Map<String, String> loteDoEvento = new HashMap<>();
	private final Map<String, String> ingressoDoLote = new HashMap<>();
	private final Set<String> ingressosInvalidos = new HashSet<>();
	private final Map<String, String> reservas = new HashMap<>();
	private final Set<String> reservasCanceladas = new HashSet<>();

	private final RelogioMutavel relogio = new RelogioMutavel();
	private final ISegurancaServico segurancaServico = mock(ISegurancaServico.class);
	private final IEventoRepositorio repositorio = mock(IEventoRepositorio.class);
	private final ILocalConsulta localConsulta = mock(ILocalConsulta.class);
	private final IPedidoCancelamento pedidoCancelamento = mock(IPedidoCancelamento.class);
	private final EventoServico servico = new EventoServico(segurancaServico, repositorio, localConsulta,
			pedidoCancelamento, relogio);

	private Evento resultadoInclusao;
	private Evento resultadoBusca;
	private RuntimeException excecaoCapturada;

	public EventoStepDefinitions() {
		when(repositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> eventos.containsKey(chamada.getArgument(0).toString()));

		when(repositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> {
			EventoIdentificador identificador = chamada.getArgument(0);
			var evento = eventos.get(identificador.toString());
			if (evento == null) {
				throw new AgregadoInexistenteExcecao(
						String.format(EventoServico.IDENTIFICADOR_INEXISTENTE_MODELO, identificador));
			}
			return evento;
		});

		when(repositorio.incluir(any())).thenAnswer(chamada -> {
			Evento evento = chamada.getArgument(0);
			gravar(evento);
			return evento;
		});

		doAnswer(chamada -> {
			gravar(chamada.getArgument(0));
			return null;
		}).when(repositorio).alterar(any());

		doAnswer(chamada -> {
			eventos.remove(chamada.getArgument(0).toString());
			return null;
		}).when(repositorio).excluir(any());

		when(repositorio.existePorNome(any(), any())).thenAnswer(chamada -> {
			String nome = chamada.getArgument(0);
			Optional<EventoIdentificador> ignorado = chamada.getArgument(1);
			return eventos.values().stream().anyMatch(candidato -> candidato.getNome().equalsIgnoreCase(nome)
					&& !candidato.getIdentificador().equals(ignorado));
		});

		when(localConsulta.existe(any())).thenAnswer(chamada -> locais.containsKey(chamada.getArgument(0).toString()));
		when(localConsulta.buscarCapacidade(any()))
				.thenAnswer(chamada -> locais.getOrDefault(chamada.getArgument(0).toString(), 0));

		doAnswer(chamada -> {
			var evento = chamada.getArgument(0).toString();
			pedidosDoEvento(evento).forEach(identificador -> estornos
					.computeIfAbsent(identificador, chave -> new ArrayList<>()).add(pedidos.get(identificador).valor));
			return null;
		}).when(pedidoCancelamento).estornarIntegralmentePedidosDoEvento(any());

		doAnswer(chamada -> {
			var evento = chamada.getArgument(0).toString();
			reservas.forEach((identificador, lote) -> {
				if (evento.equals(loteDoEvento.get(lote))) {
					reservasCanceladas.add(identificador);
				}
			});
			return null;
		}).when(pedidoCancelamento).cancelarReservasPendentesDoEvento(any());

		doAnswer(chamada -> {
			var evento = chamada.getArgument(0).toString();
			ingressoDoLote.forEach((ingresso, lote) -> {
				if (evento.equals(loteDoEvento.get(lote))) {
					ingressosInvalidos.add(ingresso);
				}
			});
			return null;
		}).when(pedidoCancelamento).invalidarIngressosDoEvento(any());
	}

	private void gravar(Evento evento) {
		eventos.put(evento.getIdentificador().orElseThrow().toString(), evento);
	}

	private List<String> pedidosDoEvento(String evento) {
		return pedidos.entrySet().stream()
				.filter(entrada -> evento.equals(loteDoEvento.get(entrada.getValue().lote)))
				.map(Map.Entry::getKey).toList();
	}

	private static LocalDateTime instante(String texto) {
		return texto.contains(" ") ? LocalDateTime.parse(texto.replace(' ', 'T'))
				: LocalDate.parse(texto).atTime(20, 0);
	}

	private static Evento criar(String identificador, String nome, String local, String data) {
		var inicio = instante(data);
		return new Evento(new EventoIdentificador(identificador), nome, "", CategoriaEvento.SHOW,
				ClassificacaoEtaria.LIVRE, new LocalIdentificador(local), inicio, inicio.plusHours(3),
				Optional.empty(), Optional.empty(), Optional.empty());
	}

	private Evento comLotes(Evento evento, List<Lote> lotes) {
		return new Evento(evento.getIdentificador().orElseThrow(), evento.getNome(), evento.getDescricao(),
				evento.getCategoria(), evento.getClassificacaoEtaria(), evento.getLocal(), evento.getInicio(),
				evento.getTermino(), Optional.of(evento.getSituacao()), Optional.of(lotes),
				Optional.of(evento.getCupons()));
	}

	@Quando("eu tento incluir o evento de identificador {string}, nome {string} no local {string} com início {string} e término {string}")
	public void eu_tento_incluir_o_evento_com_termino(String identificador, String nome, String local, String inicio,
			String termino) {
		try {
			resultadoInclusao = servico.incluir(new Evento(new EventoIdentificador(identificador), nome, "",
					CategoriaEvento.SHOW, ClassificacaoEtaria.LIVRE, new LocalIdentificador(local), instante(inicio),
					instante(termino), Optional.empty(), Optional.empty(), Optional.empty()));
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	@Quando("eu incluo o evento de identificador {string}, nome {string} no local {string} na data {string} com categoria {string} e classificação etária {string}")
	public void eu_incluo_o_evento_com_categoria(String identificador, String nome, String local, String data,
			String categoria, String classificacao) {
		var inicio = instante(data);
		incluir(new Evento(new EventoIdentificador(identificador), nome, "", CategoriaEvento.valueOf(categoria),
				ClassificacaoEtaria.valueOf(classificacao), new LocalIdentificador(local), inicio,
				inicio.plusHours(3), Optional.empty(), Optional.empty(), Optional.empty()));
	}

	@Entao("o evento de identificador {string} tem categoria {string} e classificação etária {string}")
	public void o_evento_tem_categoria(String identificador, String categoria, String classificacao) {
		var evento = eventos.get(identificador);
		assertEquals(CategoriaEvento.valueOf(categoria), evento.getCategoria());
		assertEquals(ClassificacaoEtaria.valueOf(classificacao), evento.getClassificacaoEtaria());
	}

	@Dado("que hoje é {string}")
	public void que_hoje_e(String data) {
		relogio.instante = instante(data).toInstant(ZoneOffset.UTC);
	}

	@Dado("que não existe nenhum evento cadastrado")
	public void que_nao_existe_nenhum_evento_cadastrado() {
		eventos.clear();
	}

	@Dado("que existe um local de identificador {string}, nome {string} e capacidade {string}")
	public void que_existe_um_local(String identificador, String nome, String capacidade) {
		locais.put(identificador, Integer.parseInt(capacidade));
	}

	@Dado("que sou um usuário administrador")
	public void que_sou_um_usuario_administrador() {
		when(segurancaServico.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())).thenReturn(true);
	}

	@Dado("que sou um usuário sem autorização de administrador")
	public void que_sou_um_usuario_sem_autorizacao() {
		when(segurancaServico.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())).thenReturn(false);
	}

	@Dado("que existe o evento de identificador {string}, nome {string} no local {string} na data {string}")
	public void que_existe_o_evento(String identificador, String nome, String local, String data) {
		gravar(criar(identificador, nome, local, data));
	}

	@Dado("que existe o evento publicado de identificador {string}, nome {string} no local {string} na data {string}")
	public void que_existe_o_evento_publicado(String identificador, String nome, String local, String data) {
		var evento = criar(identificador, nome, local, data);
		gravar(new Evento(evento.getIdentificador().orElseThrow(), evento.getNome(), evento.getDescricao(),
				evento.getCategoria(), evento.getClassificacaoEtaria(), evento.getLocal(), evento.getInicio(),
				evento.getTermino(), Optional.of(SituacaoEvento.PUBLICADO), Optional.empty(), Optional.empty()));
	}

	@Dado("que o evento {string} tem o lote {string} de quantidade {string}, preço {string} e vigência de {string} a {string}")
	public void que_o_evento_tem_o_lote(String evento, String lote, String quantidade, String preco, String inicio,
			String fim) {
		var atual = eventos.get(evento);
		var lotes = new ArrayList<>(atual.getLotes());
		lotes.add(new Lote(new LoteIdentificador(lote), lote, Integer.parseInt(quantidade),
				new Dinheiro(new BigDecimal(preco)), new Periodo(instante(inicio), instante(fim))));
		loteDoEvento.put(lote, evento);
		gravar(comLotes(atual, lotes));
	}

	@Dado("que o evento {string} foi cancelado")
	public void que_o_evento_foi_cancelado(String identificador) {
		cancelar(identificador);
		excecaoCapturada = null;
	}

	@Dado("que existe um ingresso emitido {string} do lote {string}")
	public void que_existe_um_ingresso_emitido(String ingresso, String lote) {
		ingressoDoLote.put(ingresso, lote);
	}

	@Dado("que existe um pedido pago {string} de valor {string} com os ingressos {string} e {string} do lote {string}")
	public void que_existe_um_pedido_pago(String pedido, String valor, String primeiro, String segundo, String lote) {
		pedidos.put(pedido, new Pedido(new Dinheiro(new BigDecimal(valor)), lote, List.of(primeiro, segundo)));
		ingressoDoLote.put(primeiro, lote);
		ingressoDoLote.put(segundo, lote);
	}

	@Dado("que existe uma reserva pendente {string} de quantidade {string} no lote {string}")
	public void que_existe_uma_reserva_pendente(String reserva, String quantidade, String lote) {
		reservas.put(reserva, lote);
	}

	@Quando("eu incluo o evento de identificador {string}, nome {string} no local {string} na data {string}")
	public void eu_incluo_o_evento(String identificador, String nome, String local, String data) {
		incluir(identificador, nome, local, data);
	}

	@Quando("eu tento incluir o evento de identificador {string}, nome {string} no local {string} na data {string}")
	public void eu_tento_incluir_o_evento(String identificador, String nome, String local, String data) {
		incluir(identificador, nome, local, data);
	}

	private void incluir(String identificador, String nome, String local, String data) {
		incluir(criar(identificador, nome, local, data));
	}

	private void incluir(Evento evento) {
		try {
			resultadoInclusao = servico.incluir(evento);
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	@Quando("eu busco o evento de identificador {string}")
	public void eu_busco_o_evento(String identificador) {
		buscar(identificador);
	}

	@Quando("eu tento buscar o evento de identificador {string}")
	public void eu_tento_buscar_o_evento(String identificador) {
		buscar(identificador);
	}

	private void buscar(String identificador) {
		try {
			resultadoBusca = servico.buscar(new EventoIdentificador(identificador));
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	@Quando("eu altero o evento de identificador {string} para nome {string}")
	public void eu_altero_o_evento(String identificador, String nome) {
		alterar(identificador, nome);
	}

	@Quando("eu tento alterar o evento de identificador {string} para nome {string}")
	public void eu_tento_alterar_o_evento(String identificador, String nome) {
		alterar(identificador, nome);
	}

	private void alterar(String identificador, String nome) {
		try {
			var atual = eventos.get(identificador);
			var alterado = atual == null ? criar(identificador, nome, "L1", "2027-03-15") : atual.alterar(nome, "", atual.getCategoria(), atual.getClassificacaoEtaria());
			servico.alterar(alterado);
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	@Quando("eu excluo o evento de identificador {string}")
	public void eu_excluo_o_evento(String identificador) {
		excluir(identificador);
	}

	@Quando("eu tento excluir o evento de identificador {string}")
	public void eu_tento_excluir_o_evento(String identificador) {
		excluir(identificador);
	}

	private void excluir(String identificador) {
		try {
			servico.excluir(new EventoIdentificador(identificador));
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	@Quando("eu publico o evento de identificador {string}")
	public void eu_publico_o_evento(String identificador) {
		publicar(identificador);
	}

	@Quando("eu tento publicar o evento de identificador {string}")
	public void eu_tento_publicar_o_evento(String identificador) {
		publicar(identificador);
	}

	private void publicar(String identificador) {
		try {
			servico.publicar(new EventoIdentificador(identificador));
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	@Quando("eu reagendo o evento de identificador {string} para a data {string}")
	public void eu_reagendo_o_evento(String identificador, String data) {
		reagendar(identificador, data);
	}

	@Quando("eu tento reagendar o evento de identificador {string} para a data {string}")
	public void eu_tento_reagendar_o_evento(String identificador, String data) {
		reagendar(identificador, data);
	}

	private void reagendar(String identificador, String data) {
		try {
			var inicio = instante(data);
			servico.reagendar(new EventoIdentificador(identificador), inicio, inicio.plusHours(3));
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	@Quando("eu cancelo o evento de identificador {string}")
	public void eu_cancelo_o_evento(String identificador) {
		cancelar(identificador);
	}

	@Quando("eu tento cancelar o evento de identificador {string}")
	public void eu_tento_cancelar_o_evento(String identificador) {
		cancelar(identificador);
	}

	private void cancelar(String identificador) {
		try {
			servico.cancelar(new EventoIdentificador(identificador));
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	@Entao("o evento é incluído com sucesso")
	public void o_evento_e_incluido_com_sucesso() {
		assertNull(excecaoCapturada);
		assertNotNull(resultadoInclusao);
	}

	@Entao("o evento é alterado com sucesso")
	public void o_evento_e_alterado_com_sucesso() {
		assertNull(excecaoCapturada);
	}

	@Entao("o evento é excluído com sucesso")
	public void o_evento_e_excluido_com_sucesso() {
		assertNull(excecaoCapturada);
	}

	@Entao("o evento é publicado com sucesso")
	public void o_evento_e_publicado_com_sucesso() {
		assertNull(excecaoCapturada);
	}

	@Entao("o reagendamento é realizado com sucesso")
	public void o_reagendamento_e_realizado_com_sucesso() {
		assertNull(excecaoCapturada);
	}

	@Entao("o cancelamento é realizado com sucesso")
	public void o_cancelamento_e_realizado_com_sucesso() {
		assertNull(excecaoCapturada);
	}

	@Entao("o evento de identificador {string} passa a existir")
	public void o_evento_passa_a_existir(String identificador) {
		assertTrue(eventos.containsKey(identificador));
	}

	@Entao("o evento de identificador {string} continua a existir")
	public void o_evento_continua_a_existir(String identificador) {
		assertTrue(eventos.containsKey(identificador));
	}

	@Entao("o evento de identificador {string} deixa de existir")
	public void o_evento_deixa_de_existir(String identificador) {
		assertFalse(eventos.containsKey(identificador));
	}

	@Entao("o evento de identificador {string} está na situação {string}")
	public void o_evento_esta_na_situacao(String identificador, String situacao) {
		assertEquals(situacao.toUpperCase(), eventos.get(identificador).getSituacao().name());
	}

	@Entao("o evento de identificador {string} continua na situação {string}")
	public void o_evento_continua_na_situacao(String identificador, String situacao) {
		o_evento_esta_na_situacao(identificador, situacao);
	}

	@Entao("o evento de identificador {string} passa a ter nome {string}")
	public void o_evento_passa_a_ter_nome(String identificador, String nome) {
		assertEquals(nome, eventos.get(identificador).getNome());
	}

	@Entao("o evento de identificador {string} passa a ter data {string}")
	public void o_evento_passa_a_ter_data(String identificador, String data) {
		assertEquals(instante(data), eventos.get(identificador).getInicio());
	}

	@Entao("o evento de identificador {string} continua a ter data {string}")
	public void o_evento_continua_a_ter_data(String identificador, String data) {
		o_evento_passa_a_ter_data(identificador, data);
	}

	@Entao("o evento encontrado tem nome {string} e data {string}")
	public void o_evento_encontrado_tem(String nome, String data) {
		assertEquals(nome, resultadoBusca.getNome());
		assertEquals(instante(data), resultadoBusca.getInicio());
	}

	@Entao("a inclusão é rejeitada por falta de autorização")
	public void a_inclusao_e_rejeitada_por_falta_de_autorizacao() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}

	@Entao("a alteração é rejeitada por falta de autorização")
	public void a_alteracao_e_rejeitada_por_falta_de_autorizacao() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}

	@Entao("a publicação é rejeitada por falta de autorização")
	public void a_publicacao_e_rejeitada_por_falta_de_autorizacao() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}

	@Entao("o reagendamento é rejeitado por falta de autorização")
	public void o_reagendamento_e_rejeitado_por_falta_de_autorizacao() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}

	@Entao("a inclusão é rejeitada porque já existe um evento com o identificador {string}")
	public void a_inclusao_e_rejeitada_pelo_identificador(String identificador) {
		assertInstanceOf(AgregadoExistenteExcecao.class, excecaoCapturada);
		assertEquals(String.format(EventoServico.IDENTIFICADOR_EXISTENTE_MODELO, identificador),
				excecaoCapturada.getMessage());
	}

	@Entao("a busca é rejeitada porque não existe evento com o identificador {string}")
	public void a_busca_e_rejeitada_por_inexistencia(String identificador) {
		assertMensagemDeInexistencia(identificador);
	}

	@Entao("a alteração é rejeitada porque não existe evento com o identificador {string}")
	public void a_alteracao_e_rejeitada_por_inexistencia(String identificador) {
		assertMensagemDeInexistencia(identificador);
	}

	private void assertMensagemDeInexistencia(String identificador) {
		assertInstanceOf(AgregadoInexistenteExcecao.class, excecaoCapturada);
		assertEquals(String.format(EventoServico.IDENTIFICADOR_INEXISTENTE_MODELO, identificador),
				excecaoCapturada.getMessage());
	}

	@Entao("a operação é recusada com a mensagem {string}")
	public void a_operacao_e_recusada(String mensagem) {
		assertNotNull(excecaoCapturada);
		assertEquals(mensagem, excecaoCapturada.getMessage());
	}

	@Entao("a publicação é rejeitada porque o evento não possui nenhum lote válido")
	public void a_publicacao_e_rejeitada_sem_lote_valido() {
		assertNotNull(excecaoCapturada);
		assertTrue(excecaoCapturada.getMessage().contains("não possui nenhum lote válido"));
	}

	@Entao("a publicação é rejeitada porque a soma dos lotes {string} excede a capacidade do local {string}")
	public void a_publicacao_e_rejeitada_por_capacidade(String soma, String capacidade) {
		assertNotNull(excecaoCapturada);
		assertEquals(String.format(Evento.CAPACIDADE_EXCEDIDA_MODELO, Integer.parseInt(soma),
				Integer.parseInt(capacidade)), excecaoCapturada.getMessage());
	}

	@Entao("a exclusão é rejeitada porque o evento {string} já foi publicado")
	public void a_exclusao_e_rejeitada_por_publicacao(String identificador) {
		assertNotNull(excecaoCapturada);
		assertEquals(String.format(Evento.JA_PUBLICADO_MODELO, identificador), excecaoCapturada.getMessage());
	}

	@Entao("o reagendamento é rejeitado porque a nova data é incompatível com a vigência do lote {string}")
	public void o_reagendamento_e_rejeitado_por_vigencia(String lote) {
		assertNotNull(excecaoCapturada);
		assertEquals(String.format(Evento.VIGENCIA_INCOMPATIVEL_MODELO, lote), excecaoCapturada.getMessage());
	}

	@Entao("o cancelamento é rejeitado porque o evento {string} não está publicado")
	public void o_cancelamento_e_rejeitado_por_nao_publicado(String identificador) {
		assertNotNull(excecaoCapturada);
		assertEquals(String.format(Evento.NAO_PUBLICADO_MODELO, identificador), excecaoCapturada.getMessage());
	}

	@Entao("o cancelamento é rejeitado porque o evento {string} já está cancelado")
	public void o_cancelamento_e_rejeitado_por_ja_cancelado(String identificador) {
		assertNotNull(excecaoCapturada);
		assertEquals(String.format(Evento.JA_CANCELADO_MODELO, identificador), excecaoCapturada.getMessage());
	}

	@Entao("o lote {string} não aceita novas reservas")
	public void o_lote_nao_aceita_novas_reservas(String lote) {
		var evento = eventos.get(loteDoEvento.get(lote));
		assertEquals(SituacaoEvento.CANCELADO, evento.getSituacao());
	}

	@Entao("o ingresso {string} está inválido")
	public void o_ingresso_esta_invalido(String ingresso) {
		assertTrue(ingressosInvalidos.contains(ingresso));
	}

	@Entao("o ingresso {string} continua válido")
	public void o_ingresso_continua_valido(String ingresso) {
		assertFalse(ingressosInvalidos.contains(ingresso));
	}

	@Entao("a reserva {string} está cancelada")
	public void a_reserva_esta_cancelada(String reserva) {
		assertTrue(reservasCanceladas.contains(reserva));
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
}
