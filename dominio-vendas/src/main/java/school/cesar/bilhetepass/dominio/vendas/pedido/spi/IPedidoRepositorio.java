package school.cesar.bilhetepass.dominio.vendas.pedido.spi;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;
import school.cesar.bilhetepass.dominio.vendas.pedido.CodigoValidacao;
import school.cesar.bilhetepass.dominio.vendas.pedido.LoteIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.Pedido;
import school.cesar.bilhetepass.dominio.vendas.pedido.PedidoIdentificador;

public interface IPedidoRepositorio extends IAgregadoRepositorio<PedidoIdentificador, Pedido> {
	/**
	 * Soma as unidades do lote em pedidos reservados, aguardando aprovação ou
	 * aprovados, isto é, não expirados.
	 */
	int contarUnidadesComprometidas(LoteIdentificador lote);

	/**
	 * Lista os pedidos ainda aguardando pagamento ou aprovação cujo prazo de
	 * reserva já terminou em {@code agora}, para que sejam expirados.
	 */
	List<PedidoIdentificador> listarReservasVencidas(Instant agora);

	/**
	 * Busca o pedido que possui, ou possuiu antes de uma transferência, um
	 * ingresso com o código de validação informado.
	 */
	Optional<Pedido> buscarPorCodigoValidacao(CodigoValidacao codigo);
}
