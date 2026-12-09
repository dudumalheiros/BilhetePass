package school.cesar.bilhetepass.dominio.vendas;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import school.cesar.bilhetepass.dominio.Autorizacao;
import school.cesar.bilhetepass.dominio.vendas.filaespera.FilaEspera;
import school.cesar.bilhetepass.dominio.vendas.filaespera.FilaEsperaIdentificador;
import school.cesar.bilhetepass.dominio.vendas.filaespera.FilaEsperaServico;
import school.cesar.bilhetepass.dominio.vendas.filaespera.SituacaoFilaEspera;
import school.cesar.bilhetepass.dominio.vendas.filaespera.spi.IFilaEsperaRepositorio;
import school.cesar.bilhetepass.dominio.vendas.pedido.CupomCodigo;
import school.cesar.bilhetepass.dominio.vendas.pedido.CupomVenda;
import school.cesar.bilhetepass.dominio.vendas.pedido.CodigoValidacao;
import school.cesar.bilhetepass.dominio.vendas.pedido.EventoIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.LoteIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.LoteVenda;
import school.cesar.bilhetepass.dominio.vendas.pedido.Pedido;
import school.cesar.bilhetepass.dominio.vendas.pedido.PedidoIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.PedidoServico;
import school.cesar.bilhetepass.dominio.vendas.pedido.PeriodoEvento;
import school.cesar.bilhetepass.dominio.vendas.pedido.Email;
import school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoEvento;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.ICategoriaEspecialConsulta;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.IContatoUsuarioConsulta;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.IEquipeEntradaConsulta;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.IEventoConsulta;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.IOfertaFilaConsulta;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.IPedidoRepositorio;

/**
 * Estado compartilhado pelas step definitions de um cenário: relógio,
 * segurança, repositórios simulados e serviços.
 */
public final class Mundo {
	public static final Instant DIA = Instant.parse("2026-12-10T00:00:00Z");

	private static Mundo atual = new Mundo();

	public final RelogioMutavel relogio = new RelogioMutavel(DIA.plusSeconds(10 * 3600));
	public final Map<PedidoIdentificador, Pedido> pedidos = new LinkedHashMap<>();
	public final Map<FilaEsperaIdentificador, FilaEspera> filas = new LinkedHashMap<>();
	public final Map<String, LoteVenda> lotes = new LinkedHashMap<>();
	public final Map<String, Integer> unidadesExternas = new LinkedHashMap<>();
	public final Map<String, CupomVenda> cupons = new LinkedHashMap<>();
	public final Set<String> categoriasAutorizadas = new HashSet<>();
	public final Set<String> papeis = new HashSet<>(Set.of(Autorizacao.USUARIO.name()));
	public final Map<String, FilaEsperaIdentificador> entradasPorComprador = new LinkedHashMap<>();
	public final Set<String> equipe = new HashSet<>();
	public final Map<String, String> emails = new LinkedHashMap<>();
	public final List<CodigoValidacao> codigosOriginais = new ArrayList<>();

	public EventoIdentificador evento = new EventoIdentificador("Festival de Verão");
	public SituacaoEvento situacaoEvento = SituacaoEvento.PUBLICADO;
	public String usuario = "Lucas";
	public PedidoIdentificador pedidoAtual;
	public Pedido resultadoPedido;
	public RuntimeException excecao;
	public String comprador = "Lucas";
	public PeriodoEvento periodo = new PeriodoEvento(DIA.plusSeconds(20 * 3600L), DIA.plusSeconds(23 * 3600L),
			ZoneOffset.UTC);
	public school.cesar.bilhetepass.dominio.vendas.pedido.PedidoIngresso ingressoConsultado;
	public CodigoValidacao codigoAnterior;
	public school.cesar.bilhetepass.dominio.vendas.pedido.LeituraIngresso leitura;

	private final ISegurancaServico segurancaServico = mock(ISegurancaServico.class);
	private final IPedidoRepositorio pedidoRepositorio = mock(IPedidoRepositorio.class);
	private final IFilaEsperaRepositorio filaRepositorio = mock(IFilaEsperaRepositorio.class);
	private final IEventoConsulta eventoConsulta = mock(IEventoConsulta.class);
	private final ICategoriaEspecialConsulta categoriaConsulta = mock(ICategoriaEspecialConsulta.class);
	private final IOfertaFilaConsulta ofertaConsulta = mock(IOfertaFilaConsulta.class);
	private final IEquipeEntradaConsulta equipeConsulta = mock(IEquipeEntradaConsulta.class);
	private final IContatoUsuarioConsulta contatoConsulta = mock(IContatoUsuarioConsulta.class);

	public final PedidoServico pedidoServico;
	public final FilaEsperaServico filaServico;

	private int proximoPedido = 1;
	private int proximaEntrada = 1;

	private Mundo() {
		when(segurancaServico.getUsuario()).thenAnswer(chamada -> usuario);
		when(segurancaServico.possuiAutorizacao(anyString()))
				.thenAnswer(chamada -> papeis.contains((String) chamada.getArgument(0)));

		configurarEventos();
		configurarPedidos();
		configurarFila();

		pedidoServico = new PedidoServico(segurancaServico, pedidoRepositorio, eventoConsulta, categoriaConsulta,
				ofertaConsulta, equipeConsulta, contatoConsulta, relogio);
		filaServico = new FilaEsperaServico(segurancaServico, filaRepositorio, pedidoRepositorio, eventoConsulta,
				pedidoServico, relogio);
	}

	public static Mundo atual() {
		return atual;
	}

	public static Mundo reiniciar() {
		atual = new Mundo();
		return atual;
	}

	private void configurarEventos() {
		when(eventoConsulta.buscarSituacao(any())).thenAnswer(chamada -> situacaoEvento);
		when(eventoConsulta.buscarLote(any())).thenAnswer(chamada -> {
			LoteIdentificador lote = chamada.getArgument(0);
			var encontrado = lotes.get(lote.toString());
			if (encontrado == null) {
				throw new NoSuchElementException("Não existe o lote " + lote);
			}
			return encontrado;
		});
		when(eventoConsulta.existeCupom(any(), any())).thenAnswer(chamada -> cupons.containsKey(chamada.getArgument(0).toString()));
		when(eventoConsulta.buscarCupom(any(), any())).thenAnswer(chamada -> cupons.get(chamada.getArgument(0).toString()));
		when(categoriaConsulta.possuiAutorizacao(anyString(), anyString(), any(), any()))
				.thenAnswer(chamada -> categoriasAutorizadas.contains((String) chamada.getArgument(1)));
		when(eventoConsulta.buscarPeriodo(any())).thenAnswer(chamada -> periodo);
		when(equipeConsulta.integraEquipe(anyString(), any()))
				.thenAnswer(chamada -> equipe.contains((String) chamada.getArgument(0)));
		when(equipeConsulta.integraAlgumaEquipe(anyString()))
				.thenAnswer(chamada -> equipe.contains((String) chamada.getArgument(0)));
		when(contatoConsulta.buscarEmail(anyString())).thenAnswer(chamada -> Optional
				.ofNullable(emails.get((String) chamada.getArgument(0))).map(Email::new));
		when(ofertaConsulta.contarUnidadesOfertadas(any()))
				.thenAnswer(chamada -> contarOfertas(chamada.getArgument(0)));
	}

	private void configurarPedidos() {
		when(pedidoRepositorio.incluir(any())).thenAnswer(chamada -> {
			Pedido pedido = chamada.getArgument(0);
			var identificador = new PedidoIdentificador(String.valueOf(proximoPedido++));
			var incluido = pedido.comIdentificador(identificador);
			pedidos.put(identificador, incluido);
			return incluido;
		});
		when(pedidoRepositorio.buscarPorCodigoValidacao(any()))
				.thenAnswer(chamada -> pedidos.values().stream()
						.filter(p -> p.buscarNumeroPorCodigo(chamada.getArgument(0)).isPresent()).findFirst());
		when(pedidoRepositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> pedidos.containsKey(chamada.getArgument(0)));
		when(pedidoRepositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> {
			PedidoIdentificador identificador = chamada.getArgument(0);
			var pedido = pedidos.get(identificador);
			if (pedido == null) {
				throw new AgregadoInexistenteExcecao(
						String.format(PedidoServico.IDENTIFICADOR_INEXISTENTE_MODELO, identificador));
			}
			return pedido;
		});
		doAnswer(chamada -> {
			Pedido pedido = chamada.getArgument(0);
			pedidos.put(pedido.getIdentificador().orElseThrow(), pedido);
			return null;
		}).when(pedidoRepositorio).alterar(any());
		doAnswer(chamada -> {
			pedidos.remove(chamada.getArgument(0));
			return null;
		}).when(pedidoRepositorio).excluir(any());
		when(pedidoRepositorio.contarUnidadesComprometidas(any()))
				.thenAnswer(chamada -> contarComprometidas(chamada.getArgument(0)));
		when(pedidoRepositorio.contarIngressosDaCategoria(any(), any(), any())).thenAnswer(chamada -> (int) pedidos
				.values().stream()
				.filter(p -> p.getComprador().equals(chamada.getArgument(0))
						&& p.getEvento().equals(chamada.getArgument(1))
						&& p.getSituacao() != school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoPedido.EXPIRADO)
				.flatMap(p -> p.getIngressos().stream())
				.filter(i -> i.getCategoria().equals(java.util.Optional.of((String) chamada.getArgument(2)))
						&& (i.getSituacao() == school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoIngresso.VALIDO
								|| i.getSituacao() == school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoIngresso.UTILIZADO))
				.count());
	}

	private void configurarFila() {
		when(filaRepositorio.incluir(any())).thenAnswer(chamada -> {
			FilaEspera entrada = chamada.getArgument(0);
			var identificador = new FilaEsperaIdentificador("fila-" + proximaEntrada++);
			var incluida = entrada.comIdentificador(identificador);
			filas.put(identificador, incluida);
			return incluida;
		});
		when(filaRepositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> filas.containsKey(chamada.getArgument(0)));
		when(filaRepositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> {
			FilaEsperaIdentificador identificador = chamada.getArgument(0);
			var entrada = filas.get(identificador);
			if (entrada == null) {
				throw new AgregadoInexistenteExcecao(
						String.format(FilaEsperaServico.IDENTIFICADOR_INEXISTENTE_MODELO, identificador));
			}
			return entrada;
		});
		doAnswer(chamada -> {
			FilaEspera entrada = chamada.getArgument(0);
			filas.put(entrada.getIdentificador().orElseThrow(), entrada);
			return null;
		}).when(filaRepositorio).alterar(any());
		doAnswer(chamada -> {
			filas.remove(chamada.getArgument(0));
			return null;
		}).when(filaRepositorio).excluir(any());
		when(filaRepositorio.existeAtivaPorCompradorELote(anyString(), any())).thenAnswer(chamada -> {
			String comprador = chamada.getArgument(0);
			LoteIdentificador lote = chamada.getArgument(1);
			return filas.values().stream().anyMatch(
					e -> e.isAtiva() && e.getComprador().equals(comprador) && e.getLote().equals(lote));
		});
		when(filaRepositorio.existeAguardandoPorLote(any())).thenAnswer(chamada -> filas.values().stream()
				.anyMatch(e -> e.getSituacao() == SituacaoFilaEspera.AGUARDANDO
						&& e.getLote().equals(chamada.getArgument(0))));
		when(filaRepositorio.buscarPrimeiraAguardandoPorLote(any()))
				.thenAnswer(chamada -> filas.values().stream()
						.filter(e -> e.getSituacao() == SituacaoFilaEspera.AGUARDANDO
								&& e.getLote().equals(chamada.getArgument(0)))
						.findFirst().orElseThrow());
		when(filaRepositorio.contarAtivasAnteriores(any())).thenAnswer(chamada -> {
			FilaEspera alvo = chamada.getArgument(0);
			var anteriores = 0;
			for (var entrada : filas.values()) {
				if (entrada.getIdentificador().equals(alvo.getIdentificador())) {
					break;
				}
				if (entrada.isAtiva() && entrada.getLote().equals(alvo.getLote())) {
					anteriores++;
				}
			}
			return anteriores;
		});
		when(filaRepositorio.contarOfertasAtivasPorLote(any()))
				.thenAnswer(chamada -> contarOfertas(chamada.getArgument(0)));
	}

	private int contarOfertas(LoteIdentificador lote) {
		return (int) filas.values().stream()
				.filter(e -> e.getSituacao() == SituacaoFilaEspera.OFERTADA && e.getLote().equals(lote)).count();
	}

	private int contarComprometidas(LoteIdentificador lote) {
		var emPedidos = pedidos.values().stream().mapToInt(p -> p.getUnidadesComprometidas(lote)).sum();
		return emPedidos + unidadesExternas.getOrDefault(lote.toString(), 0);
	}

	public int livres(String lote) {
		var loteVenda = lotes.get(lote);
		var identificador = new LoteIdentificador(lote);
		return loteVenda.livres(contarComprometidas(identificador), contarOfertas(identificador));
	}

	public int ofertadas(String lote) {
		return contarOfertas(new LoteIdentificador(lote));
	}

	public int comprometidas(String lote) {
		return contarComprometidas(new LoteIdentificador(lote));
	}

	public void adicionarLote(String nome, int quantidade, BigDecimal preco) {
		lotes.put(nome, loteVigente(nome, quantidade, preco));
	}

	public LoteVenda loteVigente(String nome, int quantidade, BigDecimal preco) {
		return new LoteVenda(new LoteIdentificador(nome), evento, quantidade,
				new school.cesar.bilhetepass.dominio.vendas.pedido.Dinheiro(preco), DIA.minusSeconds(9 * 86400),
				DIA.plusSeconds(22 * 86400));
	}

	public CupomVenda cupom(String codigo, boolean percentual, BigDecimal valor, boolean ativo, Instant validade,
			int usos) {
		return new CupomVenda(new CupomCodigo(codigo),
				percentual ? school.cesar.bilhetepass.dominio.vendas.pedido.TipoDesconto.PERCENTUAL
						: school.cesar.bilhetepass.dominio.vendas.pedido.TipoDesconto.VALOR_FIXO,
				valor, ativo, validade, usos);
	}

	public Instant horario(int hora, int minuto) {
		return DIA.plusSeconds(hora * 3600L + minuto * 60L);
	}

	/** Executa a ação como o sistema, isto é, com o papel de administrador. */
	public <T> T comoSistema(Supplier<T> acao) {
		var anteriores = Set.copyOf(papeis);
		papeis.clear();
		papeis.add(Autorizacao.ADMINISTRADOR.name());
		try {
			return acao.get();
		} finally {
			papeis.clear();
			papeis.addAll(anteriores);
		}
	}

	/** Executa a ação como o comprador informado. */
	public <T> T como(String comprador, Supplier<T> acao) {
		var anterior = usuario;
		usuario = comprador;
		try {
			return acao.get();
		} finally {
			usuario = anterior;
		}
	}

	public Pedido pedido() {
		return pedidos.get(pedidoAtual);
	}

	/** Captura a exceção lançada pela ação, para ser verificada no passo Então. */
	public void tentar(Runnable acao) {
		excecao = null;
		try {
			acao.run();
		} catch (RuntimeException e) {
			excecao = e;
		}
	}

	public static final class RelogioMutavel extends Clock {
		private Instant instante;

		RelogioMutavel(Instant instante) {
			this.instante = instante;
		}

		public void definir(Instant novoInstante) {
			instante = novoInstante;
		}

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
}
