package school.cesar.bilhetepass.dominio.espacos.locacao.spi;

import java.time.Instant;
import java.time.LocalDateTime;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;
import school.cesar.bilhetepass.dominio.espacos.locacao.Locacao;
import school.cesar.bilhetepass.dominio.espacos.locacao.LocacaoIdentificador;

public interface ILocacaoRepositorio extends IAgregadoRepositorio<LocacaoIdentificador, Locacao> {
	// Há conflito com locação confirmada ou aguardando pagamento ainda dentro do prazo.
	boolean existeConflito(String espaco, LocalDateTime inicio, LocalDateTime fim, Instant reservasValidasDesde);
}
