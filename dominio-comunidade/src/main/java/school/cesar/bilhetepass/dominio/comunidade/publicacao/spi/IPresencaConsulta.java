package school.cesar.bilhetepass.dominio.comunidade.publicacao.spi;

import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;

public interface IPresencaConsulta {
	boolean compareceu(EventoIdentificador evento, String titular);
}
