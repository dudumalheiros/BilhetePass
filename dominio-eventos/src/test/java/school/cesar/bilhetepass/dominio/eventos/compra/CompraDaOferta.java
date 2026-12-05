package school.cesar.bilhetepass.dominio.eventos.compra;

import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import school.cesar.bilhetepass.dominio.vendas.pedido.*;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.*;

/** Exercita a compra usando o domínio de vendas e consultas simuladas à oferta. */
public class CompraDaOferta {
	public static final Instant INSTANTE_RESERVA = Instant.parse("2027-03-05T14:45:00Z");
	private final EventoIdentificador jazz = new EventoIdentificador("Jazz");
	private final LoteIdentificador lote = new LoteIdentificador("A");
	private final PedidoIdentificador id = new PedidoIdentificador("1");
	private final IEventoConsulta eventos = mock(IEventoConsulta.class);
	private final PedidoServico vendas;
	private Pedido pedido;
	private CupomVenda campanha;

	public CompraDaOferta() {
		var seguranca = mock(ISegurancaServico.class);
		when(seguranca.getUsuario()).thenReturn("Ana");
		when(seguranca.possuiAutorizacao("USUARIO")).thenReturn(true);
		var pedidos = mock(IPedidoRepositorio.class);
		when(pedidos.incluir(any())).thenAnswer(i -> ((Pedido)i.getArgument(0)).comIdentificador(id));
		when(pedidos.existePorIdentificador(id)).thenReturn(true);
		when(pedidos.buscarPorIdentificador(id)).thenAnswer(i -> pedido);
		doAnswer(i -> { pedido = i.getArgument(0); return null; }).when(pedidos).alterar(any());
		vendas = new PedidoServico(seguranca, pedidos, eventos, mock(ICategoriaEspecialConsulta.class),
				mock(IOfertaFilaConsulta.class), mock(IEquipeEntradaConsulta.class), mock(IContatoUsuarioConsulta.class),
				Clock.fixed(INSTANTE_RESERVA, ZoneOffset.UTC));
		when(eventos.buscarSituacao(jazz)).thenReturn(SituacaoEvento.PUBLICADO);
	}

	public void reservar(school.cesar.bilhetepass.dominio.eventos.evento.Lote oferta) {
		when(eventos.buscarLote(lote)).thenReturn(new LoteVenda(lote, jazz, oferta.getQuantidade(),
				new Dinheiro(oferta.getPreco().getValor()), oferta.getVigencia().getInicio().toInstant(ZoneOffset.UTC),
				oferta.getVigencia().getFim().toInstant(ZoneOffset.UTC), oferta.isEncerrado()));
		pedido = vendas.reservar(List.of(new SelecaoIngresso(lote, 1, Optional.empty())));
	}

	public void disponibilizarCupom(String evento, String codigo, int usos) {
		var chave = new CupomCodigo(codigo);
		var eventoCupom = new EventoIdentificador(evento);
		campanha = new CupomVenda(chave, TipoDesconto.PERCENTUAL, BigDecimal.TEN, true,
				INSTANTE_RESERVA.plusSeconds(3600), usos);
		when(eventos.existeCupom(chave, eventoCupom)).thenReturn(true);
		when(eventos.buscarCupom(chave, eventoCupom)).thenReturn(campanha);
	}

	public void aplicar(String codigo) {
		vendas.aplicarCupom(id, new CupomCodigo(codigo));
	}

	public int usosDisponiveis() {
		return campanha.getUsosDisponiveis();
	}

	public BigDecimal total() {
		return pedido.getTotal().getValor();
	}

	public Instant vencimento() {
		return pedido.getVencimento();
	}
}
