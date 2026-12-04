package school.cesar.bilhetepass.infraestrutura.atendimento.chamado;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Component;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import school.cesar.bilhetepass.dominio.Dinheiro;
import school.cesar.bilhetepass.dominio.atendimento.chamado.EventoIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.chamado.PedidoIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.chamado.SituacaoPedido;
import school.cesar.bilhetepass.dominio.atendimento.chamado.spi.IPedidoConsulta;
import school.cesar.bilhetepass.infraestrutura.vendas.pedido.IEstornoRepositorioJpa;
import school.cesar.bilhetepass.infraestrutura.vendas.pedido.IPedidoRepositorioJpa;
import school.cesar.bilhetepass.infraestrutura.vendas.pedido.PedidoJpa;

@Component
public class PedidoConsulta implements IPedidoConsulta {
	private final IPedidoRepositorioJpa repositorioJpa;
	private final IEstornoRepositorioJpa estornoRepositorioJpa;

	public PedidoConsulta(IPedidoRepositorioJpa repositorioJpa, IEstornoRepositorioJpa estornoRepositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.estornoRepositorioJpa = Objects.requireNonNull(estornoRepositorioJpa);
	}

	@Override
	public boolean existe(PedidoIdentificador pedido) {
		Objects.requireNonNull(pedido);

		return converter(pedido).map(repositorioJpa::existsById).orElse(false);
	}

	@Override
	public String buscarComprador(PedidoIdentificador pedido) {
		return buscar(pedido).getComprador();
	}

	@Override
	public EventoIdentificador buscarEvento(PedidoIdentificador pedido) {
		return new EventoIdentificador(buscar(pedido).getEvento());
	}

	@Override
	public SituacaoPedido buscarSituacao(PedidoIdentificador pedido) {
		var entidadeJpa = buscar(pedido);

		if (estornoRepositorioJpa.countByPedido(Objects.requireNonNull(entidadeJpa.getIdentificador())) > 0) {
			return SituacaoPedido.CANCELADO;
		}

		return switch (entidadeJpa.getSituacao()) {
			case APROVADO -> SituacaoPedido.PAGO;
			case EXPIRADO -> SituacaoPedido.CANCELADO;
			case AGUARDANDO_PAGAMENTO, AGUARDANDO_APROVACAO -> SituacaoPedido.PENDENTE;
		};
	}

	@Override
	public Dinheiro buscarValor(PedidoIdentificador pedido) {
		var entidadeJpa = buscar(pedido);
		var soma = entidadeJpa.getIngressos().stream().map(ingresso -> ingresso.getPreco())
				.reduce(BigDecimal.ZERO, BigDecimal::add);

		return new Dinheiro(soma.subtract(entidadeJpa.getDesconto()).max(BigDecimal.ZERO));
	}

	private PedidoJpa buscar(PedidoIdentificador pedido) {
		Objects.requireNonNull(pedido);

		return converter(pedido).flatMap(repositorioJpa::findById).orElseThrow(
				() -> new AgregadoInexistenteExcecao("Não existe pedido com o identificador " + pedido));
	}

	private static Optional<Long> converter(PedidoIdentificador pedido) {
		try {
			return Optional.of(Long.valueOf(pedido.toString()));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}
}
