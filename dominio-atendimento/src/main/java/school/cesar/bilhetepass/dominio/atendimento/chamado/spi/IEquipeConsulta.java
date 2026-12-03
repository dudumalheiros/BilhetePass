package school.cesar.bilhetepass.dominio.atendimento.chamado.spi;

import school.cesar.bilhetepass.dominio.atendimento.chamado.EventoIdentificador;

public interface IEquipeConsulta {
	boolean atendeEvento(String usuario, EventoIdentificador evento);
}
