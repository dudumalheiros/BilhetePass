package school.cesar.bilhetepass.aplicacao.eventos.evento.spi;

import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;
import school.cesar.bilhetepass.aplicacao.eventos.evento.EventoConsulta;
import school.cesar.bilhetepass.aplicacao.eventos.evento.EventoProjecao;

public interface IEventoAplicacaoRepositorio extends IAgregadoAplicacaoRepositorio<EventoProjecao, EventoConsulta> {
}
