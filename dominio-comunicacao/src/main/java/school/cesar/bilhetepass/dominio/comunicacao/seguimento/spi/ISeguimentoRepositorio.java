package school.cesar.bilhetepass.dominio.comunicacao.seguimento.spi;

import java.util.List;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;
import school.cesar.bilhetepass.dominio.comunicacao.seguimento.Seguimento;
import school.cesar.bilhetepass.dominio.comunicacao.seguimento.SeguimentoIdentificador;

public interface ISeguimentoRepositorio extends IAgregadoRepositorio<SeguimentoIdentificador, Seguimento> {
	Optional<Seguimento> buscarPor(String seguidor, String organizador);

	List<String> seguidoresDe(String organizador);

	List<String> seguidosPor(String seguidor);
}
