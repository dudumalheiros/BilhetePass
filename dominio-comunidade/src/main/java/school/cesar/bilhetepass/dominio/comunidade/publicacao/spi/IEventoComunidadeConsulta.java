package school.cesar.bilhetepass.dominio.comunidade.publicacao.spi;

import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;

/** Situação do evento no tempo, vista pela comunidade. */
public interface IEventoComunidadeConsulta {
	/** Indica se o término do evento já passou no relógio da aplicação. */
	boolean encerrado(EventoIdentificador evento);
}
