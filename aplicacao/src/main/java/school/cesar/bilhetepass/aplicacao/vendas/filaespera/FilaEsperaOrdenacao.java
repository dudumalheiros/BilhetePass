package school.cesar.bilhetepass.aplicacao.vendas.filaespera;

import dev.sauloaraujo.d5.framework.aplicacao.IOrdenacao;

public enum FilaEsperaOrdenacao implements IOrdenacao<FilaEsperaProjecao> {
	IDENTIFICADOR, COMPRADOR, LOTE, ENTRADA_EM, SITUACAO
}
