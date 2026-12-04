package school.cesar.bilhetepass.infraestrutura.eventos.evento;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.Objects;

import org.springframework.stereotype.Component;

import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;
import school.cesar.bilhetepass.dominio.eventos.evento.spi.IPedidoCancelamento;
import school.cesar.bilhetepass.dominio.vendas.filaespera.SituacaoFilaEspera;
import school.cesar.bilhetepass.infraestrutura.vendas.filaespera.FilaEsperaJpa;
import school.cesar.bilhetepass.infraestrutura.vendas.filaespera.IFilaEsperaRepositorioJpa;
import school.cesar.bilhetepass.infraestrutura.vendas.pedido.EstornoJpa;
import school.cesar.bilhetepass.infraestrutura.vendas.pedido.IEstornoRepositorioJpa;
import school.cesar.bilhetepass.infraestrutura.vendas.pedido.IPedidoRepositorioJpa;
import school.cesar.bilhetepass.infraestrutura.vendas.pedido.PedidoJpa;

@Component
public class PedidoCancelamento implements IPedidoCancelamento {
	private final IPedidoRepositorioJpa repositorioJpa;
	private final IEstornoRepositorioJpa estornoRepositorioJpa;
	private final IFilaEsperaRepositorioJpa filaEsperaRepositorioJpa;
	private final IEventoRepositorioJpa eventoRepositorioJpa;
	private final Clock relogio;

	public PedidoCancelamento(IPedidoRepositorioJpa repositorioJpa, IEstornoRepositorioJpa estornoRepositorioJpa,
			IFilaEsperaRepositorioJpa filaEsperaRepositorioJpa, IEventoRepositorioJpa eventoRepositorioJpa,
			Clock relogio) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.estornoRepositorioJpa = Objects.requireNonNull(estornoRepositorioJpa);
		this.filaEsperaRepositorioJpa = Objects.requireNonNull(filaEsperaRepositorioJpa);
		this.eventoRepositorioJpa = Objects.requireNonNull(eventoRepositorioJpa);
		this.relogio = Objects.requireNonNull(relogio);
	}

	@Override
	public void estornarIntegralmentePedidosDoEvento(EventoIdentificador evento) {
		Objects.requireNonNull(evento);

		for (var pedido : repositorioJpa.buscarPorEvento(evento.toString())) {
			var identificador = Objects.requireNonNull(pedido.getIdentificador());
			if (estornoRepositorioJpa.countByPedido(identificador) == 0) {
				estornoRepositorioJpa.save(new EstornoJpa(null, identificador, total(pedido), relogio.instant()));
			}
		}
	}

	private static BigDecimal total(PedidoJpa pedido) {
		var soma = pedido.getIngressos().stream().map(ingresso -> ingresso.getPreco()).reduce(BigDecimal.ZERO,
				BigDecimal::add);

		return soma.subtract(pedido.getDesconto()).max(BigDecimal.ZERO);
	}

	@Override
	public void cancelarReservasPendentesDoEvento(EventoIdentificador evento) {
		Objects.requireNonNull(evento);

		var lotes = eventoRepositorioJpa.findById(evento.toString())
				.map(entidadeJpa -> entidadeJpa.getLotes().stream().map(LoteJpa::getIdentificador).toList())
				.orElse(java.util.List.of());

		for (var entrada : filaEsperaRepositorioJpa.findAll()) {
			if (lotes.contains(entrada.getLote()) && entrada.getSituacao() != SituacaoFilaEspera.ENCERRADA) {
				filaEsperaRepositorioJpa.save(new FilaEsperaJpa(entrada.getIdentificador(), entrada.getComprador(),
						entrada.getLote(), entrada.getEntradaEm(), SituacaoFilaEspera.ENCERRADA, null));
			}
		}
	}

	@Override
	public void invalidarIngressosDoEvento(EventoIdentificador evento) {
		Objects.requireNonNull(evento);

		for (var pedido : repositorioJpa.buscarPorEvento(evento.toString())) {
			pedido.getIngressos().forEach(ingresso -> ingresso.invalidar());
			repositorioJpa.save(pedido);
		}
	}
}
