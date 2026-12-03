package school.cesar.bilhetepass.dominio.vendas.pedido.spi;

/**
 * Consulta às autorizações de categoria especial concedidas pelo atendimento.
 */
public interface ICategoriaEspecialConsulta {
	boolean possuiAutorizacao(String comprador, String categoria);
}
