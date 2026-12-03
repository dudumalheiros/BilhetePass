package school.cesar.bilhetepass.dominio.atendimento.chamado.spi;

import school.cesar.bilhetepass.dominio.Dinheiro;
import school.cesar.bilhetepass.dominio.atendimento.chamado.PedidoIdentificador;

public interface IPedidoReembolso {
	void registrarEstorno(PedidoIdentificador pedido, Dinheiro valor);

	void invalidarIngressos(PedidoIdentificador pedido);
}
