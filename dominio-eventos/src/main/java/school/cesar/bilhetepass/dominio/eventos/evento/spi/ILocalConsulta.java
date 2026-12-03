package school.cesar.bilhetepass.dominio.eventos.evento.spi;

import school.cesar.bilhetepass.dominio.eventos.evento.LocalIdentificador;

public interface ILocalConsulta {
	boolean existe(LocalIdentificador local);

	int buscarCapacidade(LocalIdentificador local);
}
