package school.cesar.bilhetepass.aplicacao.vendas.pedido.spi;

import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;
import school.cesar.bilhetepass.aplicacao.vendas.pedido.PedidoConsulta;
import school.cesar.bilhetepass.aplicacao.vendas.pedido.PedidoProjecao;

public interface IPedidoAplicacaoRepositorio extends IAgregadoAplicacaoRepositorio<PedidoProjecao, PedidoConsulta> {
}
