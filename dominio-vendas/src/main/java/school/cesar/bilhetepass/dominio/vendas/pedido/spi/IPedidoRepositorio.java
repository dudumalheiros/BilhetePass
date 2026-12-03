package school.cesar.bilhetepass.dominio.vendas.pedido.spi;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;
import school.cesar.bilhetepass.dominio.vendas.pedido.LoteIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.Pedido;
import school.cesar.bilhetepass.dominio.vendas.pedido.PedidoIdentificador;

public interface IPedidoRepositorio extends IAgregadoRepositorio<PedidoIdentificador, Pedido> {
	/**
	 * Soma as unidades do lote em pedidos reservados, aguardando aprovação ou
	 * aprovados, isto é, não expirados.
	 */
	int contarUnidadesComprometidas(LoteIdentificador lote);
}
