package school.cesar.bilhetepass.dominio.comunidade.publicacao.spi;

import java.util.Optional;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.Publicacao;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.PublicacaoIdentificador;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;

public interface IPublicacaoRepositorio extends IAgregadoRepositorio<PublicacaoIdentificador, Publicacao> {
	void apagarPergunta(PublicacaoIdentificador id);

	/** Avaliações do evento ocultadas pela moderação, que a equipe pode restaurar. */
	java.util.List<Publicacao> buscarAvaliacoesOcultas(EventoIdentificador evento);

	// A implementação garante a unicidade de avaliação por titular e evento também na inclusão concorrente.
	Optional<Publicacao> buscarAvaliacao(EventoIdentificador evento, String titular);
}
