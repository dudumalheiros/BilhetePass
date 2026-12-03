package school.cesar.bilhetepass.dominio.vendas.pedido.spi;

import school.cesar.bilhetepass.dominio.vendas.pedido.LoteIdentificador;

/**
 * Consulta às unidades de um lote separadas para ofertas da fila de espera.
 */
public interface IOfertaFilaConsulta {
	int contarUnidadesOfertadas(LoteIdentificador lote);
}
