package school.cesar.bilhetepass.aplicacao.eventos.evento;

import dev.sauloaraujo.d5.framework.aplicacao.IOrdenacao;

public enum EventoOrdenacao implements IOrdenacao<EventoProjecao> {
	IDENTIFICADOR, NOME, INICIO, SITUACAO
}
