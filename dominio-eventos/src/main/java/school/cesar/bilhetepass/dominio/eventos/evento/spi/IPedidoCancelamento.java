package school.cesar.bilhetepass.dominio.eventos.evento.spi;

import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;

public interface IPedidoCancelamento {
	void estornarIntegralmentePedidosDoEvento(EventoIdentificador evento);

	void cancelarReservasPendentesDoEvento(EventoIdentificador evento);

	void invalidarIngressosDoEvento(EventoIdentificador evento);
}
