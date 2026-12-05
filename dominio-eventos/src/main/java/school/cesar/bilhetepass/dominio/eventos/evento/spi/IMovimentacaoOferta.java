package school.cesar.bilhetepass.dominio.eventos.evento.spi;

import java.util.function.UnaryOperator;

import school.cesar.bilhetepass.dominio.eventos.evento.Evento;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;
import school.cesar.bilhetepass.dominio.eventos.evento.LoteIdentificador;

public interface IMovimentacaoOferta {
	boolean organiza(String usuario, EventoIdentificador evento);
	int contarComprometidas(LoteIdentificador lote);
	boolean possuiHistorico(LoteIdentificador lote);
	int vagasDisponiveis(EventoIdentificador evento);

	// Serializar a alteração com reservas do evento e persistir apenas se o comando terminar.
	void alterarOferta(EventoIdentificador evento, UnaryOperator<Evento> comando);

	// No mesmo compromisso transacional: gravar a oferta e emitir um único ingresso nominal.
	void emitirCortesia(EventoIdentificador evento, String titular, UnaryOperator<Evento> consumirCota);
}
