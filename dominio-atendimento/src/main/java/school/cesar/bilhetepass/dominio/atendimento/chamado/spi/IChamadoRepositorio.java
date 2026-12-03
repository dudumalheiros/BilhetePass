package school.cesar.bilhetepass.dominio.atendimento.chamado.spi;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;
import school.cesar.bilhetepass.dominio.atendimento.chamado.Chamado;
import school.cesar.bilhetepass.dominio.atendimento.chamado.ChamadoIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.chamado.PedidoIdentificador;

public interface IChamadoRepositorio extends IAgregadoRepositorio<ChamadoIdentificador, Chamado> {
	boolean existeReembolsoEmAnalise(PedidoIdentificador pedido);

	boolean existeAutorizacaoDeCategoriaEspecial(String comprador, String categoria);
}
