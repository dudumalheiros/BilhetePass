package school.cesar.bilhetepass.dominio.eventos.programacaodoevento.spi;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;
import school.cesar.bilhetepass.dominio.eventos.programacaodoevento.ProgramacaoDoEvento;

public interface IProgramacaoDoEventoRepositorio extends IAgregadoRepositorio<EventoIdentificador, ProgramacaoDoEvento> {
}
