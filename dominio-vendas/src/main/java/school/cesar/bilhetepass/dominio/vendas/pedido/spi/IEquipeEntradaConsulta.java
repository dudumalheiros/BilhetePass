package school.cesar.bilhetepass.dominio.vendas.pedido.spi;

import school.cesar.bilhetepass.dominio.vendas.pedido.EventoIdentificador;

/**
 * Consulta à equipe de entrada, que valida os ingressos na portaria. A equipe é
 * a mesma vinculada ao evento no atendimento.
 */
public interface IEquipeEntradaConsulta {
	boolean integraEquipe(String usuario, EventoIdentificador evento);

	boolean integraAlgumaEquipe(String usuario);
}
