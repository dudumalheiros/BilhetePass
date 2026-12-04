package school.cesar.bilhetepass.dominio.vendas.pedido;

/**
 * Situação de um ingresso emitido. Somente o ingresso {@link #VALIDO} pode ser
 * alterado, transferido, cancelado ou utilizado.
 */
public enum SituacaoIngresso {
	VALIDO, UTILIZADO, CANCELADO, INVALIDADO
}
