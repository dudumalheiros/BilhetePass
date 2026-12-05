package school.cesar.bilhetepass.dominio.comunidade.publicacao.spi;

import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;

public interface IEquipeComunidadeConsulta {
	boolean integraEquipe(String usuario, EventoIdentificador evento);
}
