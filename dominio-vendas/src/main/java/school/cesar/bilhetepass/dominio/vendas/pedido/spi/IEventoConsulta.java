package school.cesar.bilhetepass.dominio.vendas.pedido.spi;

import java.util.NoSuchElementException;

import school.cesar.bilhetepass.dominio.vendas.pedido.CupomCodigo;
import school.cesar.bilhetepass.dominio.vendas.pedido.CupomVenda;
import school.cesar.bilhetepass.dominio.vendas.pedido.EventoIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.LoteIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.LoteVenda;
import school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoEvento;

/**
 * Consulta aos conceitos do subdomínio eventos de que as vendas dependem.
 */
public interface IEventoConsulta {
	SituacaoEvento buscarSituacao(EventoIdentificador evento) throws NoSuchElementException;

	LoteVenda buscarLote(LoteIdentificador lote) throws NoSuchElementException;

	boolean existeCupom(CupomCodigo cupom);

	CupomVenda buscarCupom(CupomCodigo cupom) throws NoSuchElementException;
}
