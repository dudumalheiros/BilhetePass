package school.cesar.bilhetepass.infraestrutura.eventos.evento;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;
import java.util.function.UnaryOperator;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import school.cesar.bilhetepass.dominio.eventos.evento.*;
import school.cesar.bilhetepass.dominio.eventos.evento.spi.*;
import school.cesar.bilhetepass.dominio.vendas.pedido.CodigoValidacao;
import school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoIngresso;
import school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoPedido;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.IContatoUsuarioConsulta;
import school.cesar.bilhetepass.infraestrutura.vendas.filaespera.IFilaEsperaRepositorioJpa;
import school.cesar.bilhetepass.infraestrutura.vendas.pedido.*;

@Component
@Transactional
public class MovimentacaoOferta implements IMovimentacaoOferta {
	private final EntityManager banco;
	private final IEventoRepositorio eventos;
	private final IPedidoRepositorioJpa pedidos;
	private final IFilaEsperaRepositorioJpa fila;
	private final ILocalConsulta locais;
	private final Clock relogio;
	private final IContatoUsuarioConsulta contatos;

	public MovimentacaoOferta(EntityManager banco, IEventoRepositorio eventos, IPedidoRepositorioJpa pedidos,
			IFilaEsperaRepositorioJpa fila, ILocalConsulta locais, Clock relogio, IContatoUsuarioConsulta contatos) {
		this.banco = banco;
		this.eventos = eventos;
		this.pedidos = pedidos;
		this.fila = fila;
		this.locais = locais;
		this.relogio = relogio;
		this.contatos = contatos;
	}

	public void validarFila(String identificador, boolean ofertar) {
		String evento = banco.createQuery("select e.identificador from EventoJpa e join e.lotes l where l.identificador=:lote", String.class)
				.setParameter("lote", identificador).getSingleResult();
		var registro = banco.find(EventoJpa.class, evento, LockModeType.PESSIMISTIC_WRITE);
		var lote = registro.getLotes().stream().filter(l -> identificador.equals(l.getIdentificador())).findFirst().orElseThrow();
		if (lote.isEncerrado()) throw new IllegalStateException("Lote encerrado");
		if (ofertar && (contarComprometidas(new LoteIdentificador(identificador)) >= lote.getQuantidade()
				|| vagasDisponiveis(new EventoIdentificador(evento)) <= 0)) throw new IllegalStateException("Oferta sem vaga");
	}

	@Override
	public boolean organiza(String usuario, EventoIdentificador evento) {
		var registro = banco.find(EventoJpa.class, evento.toString());
		return registro != null && usuario.equals(registro.getOrganizador());
	}

	@Override
	public int contarComprometidas(LoteIdentificador lote) {
		return pedidos.contarUnidadesComprometidas(lote.toString()) + fila.contarOfertasAtivasPorLote(lote.toString());
	}

	@Override
	public boolean possuiHistorico(LoteIdentificador lote) {
		return pedidos.temHistorico(lote.toString()) || fila.existsByLote(lote.toString());
	}

	@Override
	public int vagasDisponiveis(EventoIdentificador id) {
		var evento = eventos.buscarPorIdentificador(id);
		int ofertas = evento.getLotes().stream().mapToInt(l ->
				fila.contarOfertasAtivasPorLote(l.getIdentificador().orElseThrow().toString())).sum();
		return locais.buscarCapacidade(evento.getLocal()) - pedidos.comprometidasNoEvento(id.toString()) - ofertas;
	}

	@Override
	public void alterarOferta(EventoIdentificador id, UnaryOperator<Evento> comando) {
		banco.find(EventoJpa.class, id.toString(), LockModeType.PESSIMISTIC_WRITE);
		eventos.alterar(comando.apply(eventos.buscarPorIdentificador(id)));
	}

	@Override
	public void emitirCortesia(EventoIdentificador id, String titular, UnaryOperator<Evento> consumirCota) {
		var email = contatos.buscarEmail(titular)
				.orElseThrow(() -> new IllegalArgumentException("Usuário titular inexistente: " + titular));
		alterarOferta(id, consumirCota);
		var ingresso = new PedidoIngressoJpa(null, "CORTESIA", "CORTESIA", BigDecimal.ZERO, titular, email.toString(),
				CodigoValidacao.gerar().toString(), false, SituacaoIngresso.VALIDO, List.of(), List.of());
		pedidos.save(new PedidoJpa(null, titular, id.toString(), null, BigDecimal.ZERO, relogio.instant(),
				SituacaoPedido.APROVADO, null, false, List.of(ingresso)));
	}
}
