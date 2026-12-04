package school.cesar.bilhetepass.aplicacao.atendimento.chamado;

import dev.sauloaraujo.d5.framework.aplicacao.IOrdenacao;

public enum ChamadoOrdenacao implements IOrdenacao<ChamadoProjecao> {
	IDENTIFICADOR, COMPRADOR, TIPO, SITUACAO, ABERTO_EM
}
