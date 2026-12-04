package school.cesar.bilhetepass.aplicacao.vendas.pedido.spi;

import java.util.List;

import school.cesar.bilhetepass.aplicacao.vendas.pedido.LoteDisponivelProjecao;

public interface ILoteDisponivelConsulta {
	/**
	 * Lista os lotes do evento com a quantidade de unidades livres para venda.
	 *
	 * @throws java.util.NoSuchElementException se o evento não existir
	 */
	List<LoteDisponivelProjecao> listarPorEvento(String evento);
}
