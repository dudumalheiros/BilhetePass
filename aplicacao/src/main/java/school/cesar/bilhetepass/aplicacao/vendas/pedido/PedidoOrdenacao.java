package school.cesar.bilhetepass.aplicacao.vendas.pedido;

import dev.sauloaraujo.d5.framework.aplicacao.IOrdenacao;

public enum PedidoOrdenacao implements IOrdenacao<PedidoProjecao> {
	IDENTIFICADOR, COMPRADOR, EVENTO, SITUACAO, CRIADO_EM
}
