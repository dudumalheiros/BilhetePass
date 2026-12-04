package school.cesar.bilhetepass.dominio.vendas.filaespera.spi;

import java.time.Instant;
import java.util.List;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;
import school.cesar.bilhetepass.dominio.vendas.filaespera.FilaEspera;
import school.cesar.bilhetepass.dominio.vendas.filaespera.FilaEsperaIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.LoteIdentificador;

public interface IFilaEsperaRepositorio extends IAgregadoRepositorio<FilaEsperaIdentificador, FilaEspera> {
	boolean existeAtivaPorCompradorELote(String comprador, LoteIdentificador lote);

	boolean existeAguardandoPorLote(LoteIdentificador lote);

	/**
	 * Busca a entrada aguardando há mais tempo, isto é, a primeira da fila.
	 */
	FilaEspera buscarPrimeiraAguardandoPorLote(LoteIdentificador lote);

	/**
	 * Conta as entradas ativas, aguardando ou ofertadas, que entraram antes.
	 */
	int contarAtivasAnteriores(FilaEspera agregado);

	/**
	 * Conta as ofertas ofertadas e ainda não aceitas, recusadas ou expiradas.
	 */
	int contarOfertasAtivasPorLote(LoteIdentificador lote);

	/**
	 * Lista as entradas ofertadas cuja oferta já venceu em {@code agora}, para
	 * que sejam expiradas.
	 */
	List<FilaEsperaIdentificador> listarOfertasVencidas(Instant agora);
}
