package school.cesar.bilhetepass.dominio.eventos.evento.spi;

import java.util.Optional;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;
import school.cesar.bilhetepass.dominio.eventos.evento.Cupom;
import school.cesar.bilhetepass.dominio.eventos.evento.CupomCodigo;
import school.cesar.bilhetepass.dominio.eventos.evento.Evento;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;
import school.cesar.bilhetepass.dominio.eventos.evento.Lote;
import school.cesar.bilhetepass.dominio.eventos.evento.LoteIdentificador;

public interface IEventoRepositorio extends IAgregadoRepositorio<EventoIdentificador, Evento> {
	boolean existePorNome(String nome, Optional<EventoIdentificador> identificadorIgnorado);

	Optional<Lote> buscarLotePorIdentificador(LoteIdentificador identificador);

	Optional<Cupom> buscarCupomPorCodigo(EventoIdentificador evento, CupomCodigo codigo);
}
