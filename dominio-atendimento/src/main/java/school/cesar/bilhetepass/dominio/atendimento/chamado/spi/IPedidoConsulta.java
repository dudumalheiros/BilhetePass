package school.cesar.bilhetepass.dominio.atendimento.chamado.spi;

import school.cesar.bilhetepass.dominio.Dinheiro;
import school.cesar.bilhetepass.dominio.atendimento.chamado.EventoIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.chamado.PedidoIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.chamado.SituacaoPedido;

public interface IPedidoConsulta {
	boolean existe(PedidoIdentificador pedido);

	String buscarComprador(PedidoIdentificador pedido);

	EventoIdentificador buscarEvento(PedidoIdentificador pedido);

	SituacaoPedido buscarSituacao(PedidoIdentificador pedido);

	Dinheiro buscarValor(PedidoIdentificador pedido);
}
