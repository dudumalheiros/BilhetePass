package school.cesar.bilhetepass.infraestrutura.atendimento.chamado;

import java.time.Clock;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Component;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import school.cesar.bilhetepass.dominio.Dinheiro;
import school.cesar.bilhetepass.dominio.atendimento.chamado.PedidoIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.chamado.spi.IPedidoReembolso;
import school.cesar.bilhetepass.infraestrutura.vendas.pedido.EstornoJpa;
import school.cesar.bilhetepass.infraestrutura.vendas.pedido.IEstornoRepositorioJpa;
import school.cesar.bilhetepass.infraestrutura.vendas.pedido.IPedidoRepositorioJpa;

@Component
public class PedidoReembolso implements IPedidoReembolso {
	private final IPedidoRepositorioJpa repositorioJpa;
	private final IEstornoRepositorioJpa estornoRepositorioJpa;
	private final Clock relogio;

	public PedidoReembolso(IPedidoRepositorioJpa repositorioJpa, IEstornoRepositorioJpa estornoRepositorioJpa,
			Clock relogio) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.estornoRepositorioJpa = Objects.requireNonNull(estornoRepositorioJpa);
		this.relogio = Objects.requireNonNull(relogio);
	}

	@Override
	public void registrarEstorno(PedidoIdentificador pedido, Dinheiro valor) {
		Objects.requireNonNull(pedido);
		Objects.requireNonNull(valor);

		var identificador = converter(pedido);
		if (estornoRepositorioJpa.countByPedido(identificador) == 0) {
			estornoRepositorioJpa.save(new EstornoJpa(null, identificador, valor.getValor(), relogio.instant()));
		}
	}

	@Override
	public void invalidarIngressos(PedidoIdentificador pedido) {
		Objects.requireNonNull(pedido);

		var entidadeJpa = repositorioJpa.findById(converter(pedido)).orElseThrow(
				() -> new AgregadoInexistenteExcecao("Não existe pedido com o identificador " + pedido));

		entidadeJpa.getIngressos().forEach(ingresso -> ingresso.invalidar());
		repositorioJpa.save(entidadeJpa);
	}

	private static Long converter(PedidoIdentificador pedido) {
		try {
			return Long.valueOf(pedido.toString());
		} catch (NumberFormatException excecao) {
			throw new AgregadoInexistenteExcecao("Não existe pedido com o identificador " + pedido);
		}
	}

	static Optional<Long> nenhum() {
		return Optional.empty();
	}
}
