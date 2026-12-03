package school.cesar.bilhetepass.dominio.atendimento.chamado.spi;

import java.time.LocalDate;

import school.cesar.bilhetepass.dominio.atendimento.chamado.EventoIdentificador;

public interface IEventoConsulta {
	LocalDate buscarData(EventoIdentificador evento);
}
