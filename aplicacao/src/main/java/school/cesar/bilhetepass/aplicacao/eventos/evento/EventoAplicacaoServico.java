package school.cesar.bilhetepass.aplicacao.eventos.evento;

import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import school.cesar.bilhetepass.aplicacao.eventos.evento.spi.IEventoAplicacaoRepositorio;
import school.cesar.bilhetepass.dominio.eventos.evento.Evento;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoAutorizacoes;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoServico;

public final class EventoAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<EventoIdentificador, Evento, EventoAutorizacoes, EventoProjecao, EventoConsulta> {
	public EventoAplicacaoServico(IEventoAplicacaoRepositorio repositorio, EventoServico servico) {
		super(repositorio, servico);
	}
}
