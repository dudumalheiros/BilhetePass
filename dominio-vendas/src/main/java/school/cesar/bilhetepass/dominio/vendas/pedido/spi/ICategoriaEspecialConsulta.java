package school.cesar.bilhetepass.dominio.vendas.pedido.spi;

import java.time.Instant;

import school.cesar.bilhetepass.dominio.vendas.pedido.EventoIdentificador;

/**
 * Consulta às autorizações de categoria especial concedidas pelo atendimento.
 */
public interface ICategoriaEspecialConsulta {
	boolean possuiAutorizacao(String comprador, String categoria, EventoIdentificador evento, Instant instante);
}
